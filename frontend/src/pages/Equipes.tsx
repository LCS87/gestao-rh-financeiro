import { useMemo, useState } from 'react';
import { CalendarDays, Pencil, Plus, Trash2, Users, X } from 'lucide-react';
import CrudLayout from '../components/CrudLayout';
import { PageLoading } from '../components/Layout';
import { SearchBar, Pagination, useSearchAndPagination } from '../components/SearchPagination';
import { useConfirm } from '../components/ConfirmDialog';
import { useToast } from '../components/Toast';
import { useAuth } from '../contexts/AuthContext';
import {
  useAlocarEquipe,
  useCampanhas,
  useCampanhasDaEquipe,
  useCreateEquipe,
  useDeleteEquipe,
  useDepartamentosOperacao,
  useDesalocarEquipe,
  useEquipes,
  useFuncionariosOperacao,
  useUpdateEquipe,
} from '../hooks/useOperacao';
import { apiErrorMessage, fmtDate } from '../lib/format';
import type { Equipe, EquipePayload } from '../types';

const FORM_VAZIO: EquipePayload = {
  nome: '',
  supervisorId: undefined,
  departamentoId: undefined,
};

export default function Equipes() {
  const { hasAnyRole } = useAuth();
  const { showToast } = useToast();
  const confirmAction = useConfirm();

  const { data: equipes = [], isLoading } = useEquipes();
  const { data: funcionarios = [] } = useFuncionariosOperacao();
  const { data: departamentos = [] } = useDepartamentosOperacao();
  const { data: campanhas = [] } = useCampanhas();

  const createMutation = useCreateEquipe();
  const updateMutation = useUpdateEquipe();
  const deleteMutation = useDeleteEquipe();
  const alocarMutation = useAlocarEquipe();
  const desalocarMutation = useDesalocarEquipe();

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Equipe | null>(null);
  const [form, setForm] = useState<EquipePayload>(FORM_VAZIO);

  const [campanhasModal, setCampanhasModal] = useState<Equipe | null>(null);
  const [campanhaId, setCampanhaId] = useState('');
  const [dataInicio, setDataInicio] = useState(new Date().toISOString().slice(0, 10));

  const { data: alocacoes = [], isLoading: carregandoAlocacoes } = useCampanhasDaEquipe(
    campanhasModal?.id
  );

  const canWrite = hasAnyRole('ADMIN', 'RH');
  const canDelete = hasAnyRole('ADMIN', 'TI');
  const canAllocate = hasAnyRole('ADMIN', 'SUPERVISOR');
  const canRemove = hasAnyRole('ADMIN', 'SUPERVISOR', 'TI');

  const nomesSupervisores = useMemo(
    () => new Map(funcionarios.map((funcionario) => [funcionario.id, funcionario.nome])),
    [funcionarios]
  );
  const nomesDepartamentos = useMemo(
    () => new Map(departamentos.map((departamento) => [departamento.id, departamento.nome])),
    [departamentos]
  );

  const campanhasDisponiveis = useMemo(() => {
    const alocadas = new Set(alocacoes.map((alocacao) => alocacao.campanhaId));
    return campanhas.filter((campanha) => !alocadas.has(campanha.id));
  }, [campanhas, alocacoes]);

  const sp = useSearchAndPagination(equipes, ['nome'], 10);

  function abrirModal(equipe?: Equipe) {
    if (equipe) {
      setEditing(equipe);
      setForm({
        nome: equipe.nome,
        supervisorId: equipe.supervisorId,
        departamentoId: equipe.departamentoId,
      });
    } else {
      setEditing(null);
      setForm(FORM_VAZIO);
    }
    setModalOpen(true);
  }

  async function salvar(event: React.FormEvent) {
    event.preventDefault();
    try {
      const payload: EquipePayload = {
        nome: form.nome,
        supervisorId: form.supervisorId || undefined,
        departamentoId: form.departamentoId || undefined,
      };
      if (editing) {
        await updateMutation.mutateAsync({ id: editing.id, payload });
        showToast('Equipe atualizada!', 'success');
      } else {
        await createMutation.mutateAsync(payload);
        showToast('Equipe criada!', 'success');
      }
      setModalOpen(false);
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao salvar equipe.'), 'error');
    }
  }

  async function excluir(equipe: Equipe) {
    const confirmado = await confirmAction({
      title: 'Excluir equipe',
      message: `Deseja excluir a equipe "${equipe.nome}"? As alocações em campanhas também serão removidas.`,
      confirmText: 'Excluir',
      variant: 'danger',
    });
    if (!confirmado) return;
    try {
      await deleteMutation.mutateAsync(equipe.id);
      showToast('Equipe excluída.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao excluir equipe.'), 'error');
    }
  }

  async function alocar(event: React.FormEvent) {
    event.preventDefault();
    if (!campanhasModal || !campanhaId) return;
    try {
      await alocarMutation.mutateAsync({
        campanhaId,
        equipeId: campanhasModal.id,
        dataInicio,
      });
      setCampanhaId('');
      showToast('Equipe alocada na campanha.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao alocar equipe.'), 'error');
    }
  }

  async function desalocar(campanhaIdAlvo: string, equipeId: string, nomeCampanha: string) {
    const confirmado = await confirmAction({
      title: 'Remover alocação',
      message: `Remover esta equipe da campanha "${nomeCampanha}"?`,
      confirmText: 'Remover',
      variant: 'danger',
    });
    if (!confirmado) return;
    try {
      await desalocarMutation.mutateAsync({ campanhaId: campanhaIdAlvo, equipeId });
      showToast('Alocação removida.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao remover alocação.'), 'error');
    }
  }

  if (isLoading) {
    return <PageLoading text="Carregando equipes..." />;
  }

  return (
    <CrudLayout
      title="Equipes"
      onAdd={canWrite ? () => abrirModal() : undefined}
      addText="Nova Equipe"
    >
      <p className="text-sm text-slate-400 mb-4">
        Equipes operacionais com supervisor e departamento. A alocação em campanhas define quais
        funcionários entram no custo e na produtividade da operação.
      </p>

      <SearchBar value={sp.search} onChange={sp.setSearch} placeholder="Buscar equipe..." />

      <div className="rounded-xl border border-slate-700 overflow-hidden mt-4">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-800 text-slate-400">
            <tr>
              <th className="px-4 py-3 font-medium">Equipe</th>
              <th className="px-4 py-3 font-medium">Supervisor</th>
              <th className="px-4 py-3 font-medium">Departamento</th>
              <th className="px-4 py-3 font-medium w-32">Ações</th>
            </tr>
          </thead>
          <tbody>
            {sp.paginated.length === 0 && (
              <tr>
                <td colSpan={4} className="px-4 py-10 text-center text-slate-400">
                  Nenhuma equipe cadastrada.
                </td>
              </tr>
            )}
            {sp.paginated.map((equipe) => (
              <tr key={equipe.id} className="border-t border-slate-700 hover:bg-slate-800/50">
                <td className="px-4 py-3">
                  <div className="font-medium text-white flex items-center gap-2">
                    <Users className="w-4 h-4 text-cyan-400" />
                    {equipe.nome}
                  </div>
                </td>
                <td className="px-4 py-3 text-slate-300">
                  {equipe.supervisorId
                    ? nomesSupervisores.get(equipe.supervisorId) ?? 'Supervisor não encontrado'
                    : '—'}
                </td>
                <td className="px-4 py-3 text-slate-300">
                  {equipe.departamentoId
                    ? nomesDepartamentos.get(equipe.departamentoId) ?? '—'
                    : '—'}
                </td>
                <td className="px-4 py-3">
                  <div className="flex gap-1">
                    <button
                      onClick={() => {
                        setCampanhasModal(equipe);
                        setCampanhaId('');
                      }}
                      className="p-2 rounded text-violet-400 hover:bg-violet-500/10"
                      title="Campanhas da equipe"
                    >
                      <CalendarDays className="w-4 h-4" />
                    </button>
                    {canWrite && (
                      <button
                        onClick={() => abrirModal(equipe)}
                        className="p-2 rounded text-slate-400 hover:bg-slate-700 hover:text-white"
                        title="Editar"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                    {canDelete && (
                      <button
                        onClick={() => excluir(equipe)}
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
          <div className="bg-slate-800 rounded-xl max-w-lg w-full p-6 border border-slate-700">
            <h2 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
              <Users className="w-5 h-5 text-cyan-400" />
              {editing ? 'Editar Equipe' : 'Nova Equipe'}
            </h2>

            <form onSubmit={salvar} className="space-y-4">
              <div>
                <label className="block text-sm text-slate-400 mb-1">Nome *</label>
                <input
                  required
                  value={form.nome}
                  onChange={(e) => setForm({ ...form, nome: e.target.value })}
                  className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                />
              </div>
              <div>
                <label className="block text-sm text-slate-400 mb-1">Supervisor</label>
                <select
                  value={form.supervisorId ?? ''}
                  onChange={(e) => setForm({ ...form, supervisorId: e.target.value || undefined })}
                  className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                >
                  <option value="">Sem supervisor</option>
                  {funcionarios.map((funcionario) => (
                    <option key={funcionario.id} value={funcionario.id}>
                      {funcionario.nome}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-sm text-slate-400 mb-1">Departamento</label>
                <select
                  value={form.departamentoId ?? ''}
                  onChange={(e) =>
                    setForm({ ...form, departamentoId: e.target.value || undefined })
                  }
                  className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                >
                  <option value="">Sem departamento</option>
                  {departamentos.map((departamento) => (
                    <option key={departamento.id} value={departamento.id}>
                      {departamento.nome}
                    </option>
                  ))}
                </select>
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

      {campanhasModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4">
          <div className="bg-slate-800 rounded-xl max-w-xl w-full p-6 border border-slate-700 max-h-[90vh] overflow-y-auto">
            <div className="flex items-start justify-between mb-4">
              <div>
                <h2 className="text-lg font-semibold text-white flex items-center gap-2">
                  <CalendarDays className="w-5 h-5 text-violet-400" />
                  Campanhas da equipe
                </h2>
                <p className="text-sm text-slate-400">{campanhasModal.nome}</p>
              </div>
              <button
                onClick={() => setCampanhasModal(null)}
                className="text-slate-400 hover:text-white"
                aria-label="Fechar"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {carregandoAlocacoes ? (
              <p className="text-slate-400 text-sm">Carregando alocações...</p>
            ) : alocacoes.length === 0 ? (
              <p className="text-slate-400 text-sm mb-4">Esta equipe ainda não está em campanha.</p>
            ) : (
              <ul className="space-y-2 mb-4">
                {alocacoes.map((alocacao) => (
                  <li
                    key={alocacao.id}
                    className="flex items-center justify-between gap-3 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2"
                  >
                    <div>
                      <div className="text-white text-sm font-medium">{alocacao.campanhaNome}</div>
                      <div className="text-xs text-slate-400">
                        desde {fmtDate(alocacao.dataInicio)}
                        {alocacao.dataFim ? ` até ${fmtDate(alocacao.dataFim)}` : ''}
                      </div>
                    </div>
                    {canRemove && (
                      <button
                        onClick={() =>
                          desalocar(alocacao.campanhaId, alocacao.equipeId, alocacao.campanhaNome)
                        }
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
                  <label className="block text-sm text-slate-400 mb-1">Campanha</label>
                  <select
                    required
                    value={campanhaId}
                    onChange={(e) => setCampanhaId(e.target.value)}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="">Selecione...</option>
                    {campanhasDisponiveis.map((campanha) => (
                      <option key={campanha.id} value={campanha.id}>
                        {campanha.nome} — {campanha.clienteNome}
                      </option>
                    ))}
                  </select>
                  {campanhasDisponiveis.length === 0 && (
                    <p className="text-xs text-amber-300 mt-1">
                      Todas as campanhas já possuem esta equipe.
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
                  disabled={alocarMutation.isPending || campanhasDisponiveis.length === 0}
                  className="w-full px-4 py-2 rounded-lg bg-violet-600 hover:bg-violet-500 text-white disabled:opacity-50 flex items-center justify-center gap-2"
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
