import { useMemo, useState } from 'react';
import { CalendarDays, Layers, Pencil, Plus, Trash2, Users, X } from 'lucide-react';
import CrudLayout from '../components/CrudLayout';
import { PageLoading } from '../components/Layout';
import { SearchBar, Pagination, useSearchAndPagination } from '../components/SearchPagination';
import { useConfirm } from '../components/ConfirmDialog';
import { useToast } from '../components/Toast';
import { useAuth } from '../contexts/AuthContext';
import {
  useAlocacoes,
  useAlocarEquipe,
  useCampanhas,
  useContratos,
  useCreateCampanha,
  useDeleteCampanha,
  useDesalocarEquipe,
  useEquipes,
  useUpdateCampanha,
} from '../hooks/useOperacao';
import { apiErrorMessage, fmtBRL, fmtDate } from '../lib/format';
import type { Campanha, CampanhaPayload, CampanhaStatus } from '../types';

const STATUS_STYLE: Record<CampanhaStatus, string> = {
  PLANEJADA: 'bg-blue-500/15 text-blue-300 border-blue-500/30',
  ATIVA: 'bg-green-500/15 text-green-400 border-green-500/30',
  PAUSADA: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  ENCERRADA: 'bg-slate-500/15 text-slate-300 border-slate-500/30',
};

interface CampanhaForm {
  contratoId: string;
  nome: string;
  descricao: string;
  status: CampanhaStatus;
  dataInicio: string;
  dataFim: string;
  metaVendasMensal: string;
}

function formVazio(): CampanhaForm {
  return {
    contratoId: '',
    nome: '',
    descricao: '',
    status: 'PLANEJADA',
    dataInicio: new Date().toISOString().slice(0, 10),
    dataFim: '',
    metaVendasMensal: '',
  };
}

export default function Campanhas() {
  const { hasAnyRole } = useAuth();
  const { showToast } = useToast();
  const confirmAction = useConfirm();

  const { data: campanhas = [], isLoading } = useCampanhas();
  const { data: contratos = [] } = useContratos();
  const { data: equipes = [] } = useEquipes();

  const createMutation = useCreateCampanha();
  const updateMutation = useUpdateCampanha();
  const deleteMutation = useDeleteCampanha();
  const alocarMutation = useAlocarEquipe();
  const desalocarMutation = useDesalocarEquipe();

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Campanha | null>(null);
  const [form, setForm] = useState<CampanhaForm>(formVazio());

  const [equipesModal, setEquipesModal] = useState<Campanha | null>(null);
  const [equipeId, setEquipeId] = useState('');
  const [dataInicio, setDataInicio] = useState(new Date().toISOString().slice(0, 10));

  const { data: alocacoes = [], isLoading: carregandoAlocacoes } = useAlocacoes(
    equipesModal?.id
  );

  const canWrite = hasAnyRole('ADMIN', 'SUPERVISOR');
  const canDelete = hasAnyRole('ADMIN', 'TI');
  const canAllocate = hasAnyRole('ADMIN', 'SUPERVISOR');

  const contratosPorId = useMemo(
    () => new Map(contratos.map((contrato) => [contrato.id, contrato])),
    [contratos]
  );

  const equipesDisponiveis = useMemo(() => {
    const alocadas = new Set(alocacoes.map((alocacao) => alocacao.equipeId));
    return equipes.filter((equipe) => !alocadas.has(equipe.id));
  }, [equipes, alocacoes]);

  const sp = useSearchAndPagination(campanhas, ['nome', 'clienteNome', 'contratoNumero'], 10);

  function abrirModal(campanha?: Campanha) {
    if (campanha) {
      setEditing(campanha);
      setForm({
        contratoId: campanha.contratoId,
        nome: campanha.nome,
        descricao: campanha.descricao ?? '',
        status: campanha.status,
        dataInicio: campanha.dataInicio ?? '',
        dataFim: campanha.dataFim ?? '',
        metaVendasMensal:
          campanha.metaVendasMensal != null ? String(campanha.metaVendasMensal) : '',
      });
    } else {
      setEditing(null);
      setForm(formVazio());
    }
    setModalOpen(true);
  }

  async function salvar(event: React.FormEvent) {
    event.preventDefault();
    try {
      const payload: CampanhaPayload = {
        contratoId: form.contratoId,
        nome: form.nome,
        descricao: form.descricao,
        status: form.status,
        dataInicio: form.dataInicio || undefined,
        dataFim: form.dataFim || undefined,
        metaVendasMensal: form.metaVendasMensal ? Number(form.metaVendasMensal) : undefined,
      };

      if (editing) {
        await updateMutation.mutateAsync({ id: editing.id, payload });
        showToast('Campanha atualizada!', 'success');
      } else {
        await createMutation.mutateAsync(payload);
        showToast('Campanha criada!', 'success');
      }
      setModalOpen(false);
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao salvar campanha.'), 'error');
    }
  }

  async function excluir(campanha: Campanha) {
    const confirmado = await confirmAction({
      title: 'Excluir campanha',
      message: `Deseja excluir a campanha "${campanha.nome}"? As alocações de equipe também serão removidas.`,
      confirmText: 'Excluir',
      variant: 'danger',
    });
    if (!confirmado) return;
    try {
      await deleteMutation.mutateAsync(campanha.id);
      showToast('Campanha excluída.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao excluir campanha.'), 'error');
    }
  }

  async function alocar(event: React.FormEvent) {
    event.preventDefault();
    if (!equipesModal || !equipeId) return;
    try {
      await alocarMutation.mutateAsync({
        campanhaId: equipesModal.id,
        equipeId,
        dataInicio,
      });
      setEquipeId('');
      showToast('Equipe alocada na campanha.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao alocar equipe.'), 'error');
    }
  }

  async function desalocar(alocacaoId: string, nomeEquipe: string) {
    if (!equipesModal) return;
    const confirmado = await confirmAction({
      title: 'Remover alocação',
      message: `Remover a equipe "${nomeEquipe}" desta campanha?`,
      confirmText: 'Remover',
      variant: 'danger',
    });
    if (!confirmado) return;
    try {
      const alocacao = alocacoes.find((item) => item.id === alocacaoId);
      if (!alocacao) return;
      await desalocarMutation.mutateAsync({
        campanhaId: alocacao.campanhaId,
        equipeId: alocacao.equipeId,
      });
      showToast('Alocação removida.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao remover alocação.'), 'error');
    }
  }

  if (isLoading) {
    return <PageLoading text="Carregando campanhas..." />;
  }

  return (
    <CrudLayout
      title="Campanhas"
      onAdd={canWrite ? () => abrirModal() : undefined}
      addText="Nova Campanha"
    >
      <p className="text-sm text-slate-400 mb-4">
        Campanhas pertencem a um contrato e concentram equipes, metas e vendas. A margem por
        campanha aparece em <span className="text-slate-200">Operação → Produtividade</span>.
      </p>

      {contratos.length === 0 && (
        <div className="mb-4 rounded-lg border border-amber-500/30 bg-amber-500/10 px-4 py-3 text-sm text-amber-200">
          Cadastre um contrato antes de criar campanhas.
        </div>
      )}

      <SearchBar
        value={sp.search}
        onChange={sp.setSearch}
        placeholder="Buscar por campanha, cliente ou contrato..."
      />

      <div className="rounded-xl border border-slate-700 overflow-hidden mt-4">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-800 text-slate-400">
            <tr>
              <th className="px-4 py-3 font-medium">Campanha</th>
              <th className="px-4 py-3 font-medium">Contrato</th>
              <th className="px-4 py-3 font-medium">Status</th>
              <th className="px-4 py-3 font-medium">Período</th>
              <th className="px-4 py-3 font-medium text-right">Meta mensal</th>
              <th className="px-4 py-3 font-medium text-center">Equipes</th>
              <th className="px-4 py-3 font-medium w-32">Ações</th>
            </tr>
          </thead>
          <tbody>
            {sp.paginated.length === 0 && (
              <tr>
                <td colSpan={7} className="px-4 py-10 text-center text-slate-400">
                  Nenhuma campanha cadastrada.
                </td>
              </tr>
            )}
            {sp.paginated.map((campanha) => (
              <tr key={campanha.id} className="border-t border-slate-700 hover:bg-slate-800/50">
                <td className="px-4 py-3">
                  <div className="font-medium text-white flex items-center gap-2">
                    <Layers className="w-4 h-4 text-violet-400" />
                    {campanha.nome}
                  </div>
                  <div className="text-xs text-slate-400">{campanha.clienteNome}</div>
                </td>
                <td className="px-4 py-3 text-slate-300">
                  {contratosPorId.get(campanha.contratoId)?.numero ?? campanha.contratoNumero}
                </td>
                <td className="px-4 py-3">
                  <span className={`px-2 py-1 rounded border text-xs ${STATUS_STYLE[campanha.status]}`}>
                    {campanha.status}
                  </span>
                </td>
                <td className="px-4 py-3 text-slate-400">
                  {fmtDate(campanha.dataInicio)} até {campanha.dataFim ? fmtDate(campanha.dataFim) : '—'}
                </td>
                <td className="px-4 py-3 text-right text-slate-300">
                  {campanha.metaVendasMensal != null ? fmtBRL(campanha.metaVendasMensal) : '—'}
                </td>
                <td className="px-4 py-3 text-center">
                  <span className="inline-flex items-center gap-1 text-slate-300">
                    <Users className="w-3.5 h-3.5" />
                    {campanha.equipesAlocadas}
                  </span>
                </td>
                <td className="px-4 py-3">
                  <div className="flex gap-1">
                    <button
                      onClick={() => {
                        setEquipesModal(campanha);
                        setEquipeId('');
                      }}
                      className="p-2 rounded text-cyan-400 hover:bg-cyan-500/10"
                      title="Gerenciar equipes"
                    >
                      <Users className="w-4 h-4" />
                    </button>
                    {canWrite && (
                      <button
                        onClick={() => abrirModal(campanha)}
                        className="p-2 rounded text-slate-400 hover:bg-slate-700 hover:text-white"
                        title="Editar"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                    {canDelete && (
                      <button
                        onClick={() => excluir(campanha)}
                        className="p-2 rounded text-slate-400 hover:bg-red-500/20 hover:text-red-400"
                        title="Excluir"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <Pagination
        currentPage={sp.currentPage}
        totalPages={sp.totalPages}
        totalItems={sp.totalItems}
        pageSize={sp.pageSize}
        onPageChange={sp.setCurrentPage}
      />

      {modalOpen && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4">
          <div className="bg-slate-800 rounded-xl max-w-2xl w-full p-6 border border-slate-700 max-h-[90vh] overflow-y-auto">
            <h2 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
              <Layers className="w-5 h-5 text-violet-400" />
              {editing ? 'Editar Campanha' : 'Nova Campanha'}
            </h2>

            <form onSubmit={salvar} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Contrato *</label>
                  <select
                    required
                    value={form.contratoId}
                    onChange={(e) => setForm({ ...form, contratoId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="">Selecione...</option>
                    {contratos.map((contrato) => (
                      <option key={contrato.id} value={contrato.id}>
                        {contrato.numero} — {contrato.clienteNome}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Nome da campanha *</label>
                  <input
                    required
                    value={form.nome}
                    onChange={(e) => setForm({ ...form, nome: e.target.value })}
                    placeholder="Ex: Cobrança PJ"
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Status</label>
                  <select
                    value={form.status}
                    onChange={(e) =>
                      setForm({ ...form, status: e.target.value as CampanhaStatus })
                    }
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="PLANEJADA">Planejada</option>
                    <option value="ATIVA">Ativa</option>
                    <option value="PAUSADA">Pausada</option>
                    <option value="ENCERRADA">Encerrada</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Meta de vendas mensal</label>
                  <input
                    type="number"
                    min="0"
                    step="0.01"
                    value={form.metaVendasMensal}
                    onChange={(e) => setForm({ ...form, metaVendasMensal: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Início</label>
                  <input
                    type="date"
                    value={form.dataInicio}
                    onChange={(e) => setForm({ ...form, dataInicio: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Fim</label>
                  <input
                    type="date"
                    value={form.dataFim}
                    onChange={(e) => setForm({ ...form, dataFim: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div className="md:col-span-2">
                  <label className="block text-sm text-slate-400 mb-1">Descrição</label>
                  <textarea
                    rows={3}
                    value={form.descricao}
                    onChange={(e) => setForm({ ...form, descricao: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
              </div>

              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setModalOpen(false)}
                  className="px-4 py-2 rounded-lg border border-slate-600 text-slate-300"
                >
                  Cancelar
                </button>
                <button
                  type="submit"
                  disabled={createMutation.isPending || updateMutation.isPending}
                  className="px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-500 text-white disabled:opacity-50 flex items-center gap-2"
                >
                  <Plus className="w-4 h-4" />
                  {editing ? 'Salvar' : 'Criar'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {equipesModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4">
          <div className="bg-slate-800 rounded-xl max-w-xl w-full p-6 border border-slate-700 max-h-[90vh] overflow-y-auto">
            <div className="flex items-start justify-between mb-4">
              <div>
                <h2 className="text-lg font-semibold text-white flex items-center gap-2">
                  <Users className="w-5 h-5 text-cyan-400" />
                  Equipes da campanha
                </h2>
                <p className="text-sm text-slate-400">{equipesModal.nome}</p>
              </div>
              <button
                onClick={() => setEquipesModal(null)}
                className="text-slate-400 hover:text-white"
                aria-label="Fechar"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {carregandoAlocacoes ? (
              <p className="text-slate-400 text-sm">Carregando alocações...</p>
            ) : alocacoes.length === 0 ? (
              <p className="text-slate-400 text-sm mb-4">
                Nenhuma equipe alocada. Sem equipe, a campanha não entra no cálculo de custo.
              </p>
            ) : (
              <ul className="space-y-2 mb-4">
                {alocacoes.map((alocacao) => (
                  <li
                    key={alocacao.id}
                    className="flex items-center justify-between gap-3 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2"
                  >
                    <div>
                      <div className="text-white text-sm font-medium">{alocacao.equipeNome}</div>
                      <div className="text-xs text-slate-400">
                        {alocacao.supervisorNome ? `Supervisor: ${alocacao.supervisorNome}` : 'Sem supervisor'}
                        {' · '}
                        desde {fmtDate(alocacao.dataInicio)}
                      </div>
                    </div>
                    {canAllocate && (
                      <button
                        onClick={() => desalocar(alocacao.id, alocacao.equipeNome)}
                        className="p-2 rounded text-slate-400 hover:bg-red-500/20 hover:text-red-400"
                        title="Remover alocação"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    )}
                  </li>
                ))}
              </ul>
            )}

            {canAllocate && (
              <form onSubmit={alocar} className="border-t border-slate-700 pt-4 space-y-3">
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Equipe</label>
                  <select
                    required
                    value={equipeId}
                    onChange={(e) => setEquipeId(e.target.value)}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="">Selecione...</option>
                    {equipesDisponiveis.map((equipe) => (
                      <option key={equipe.id} value={equipe.id}>
                        {equipe.nome}
                      </option>
                    ))}
                  </select>
                  {equipesDisponiveis.length === 0 && (
                    <p className="text-xs text-amber-300 mt-1">
                      Todas as equipes já estão alocadas nesta campanha.
                    </p>
                  )}
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Início da alocação</label>
                  <input
                    type="date"
                    required
                    value={dataInicio}
                    onChange={(e) => setDataInicio(e.target.value)}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <button
                  type="submit"
                  disabled={alocarMutation.isPending || equipesDisponiveis.length === 0}
                  className="w-full px-4 py-2 rounded-lg bg-cyan-600 hover:bg-cyan-500 text-white disabled:opacity-50 flex items-center justify-center gap-2"
                >
                  <CalendarDays className="w-4 h-4" />
                  Alocar equipe
                </button>
              </form>
            )}
          </div>
        </div>
      )}
    </CrudLayout>
  );
}
