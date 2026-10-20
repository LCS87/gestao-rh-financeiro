import { useMemo, useState } from 'react';
import { FileText, Pencil, Plus, Trash2 } from 'lucide-react';
import CrudLayout from '../components/CrudLayout';
import { PageLoading } from '../components/Layout';
import { SearchBar, Pagination, useSearchAndPagination } from '../components/SearchPagination';
import { useConfirm } from '../components/ConfirmDialog';
import { useToast } from '../components/Toast';
import { useAuth } from '../contexts/AuthContext';
import {
  useClientes,
  useContratos,
  useCreateContrato,
  useDeleteContrato,
  useUpdateContrato,
} from '../hooks/useOperacao';
import { apiErrorMessage, fmtBRL, fmtDate } from '../lib/format';
import type {
  Contrato,
  ContratoStatus,
  ModeloCobranca,
} from '../types';

const MODELO_LABEL: Record<ModeloCobranca, string> = {
  POSICAO: 'Por posição',
  HORA: 'Por hora',
  ATENDIMENTO: 'Por atendimento',
  VENDA: 'Por venda',
  MISTO: 'Misto',
};

const STATUS_STYLE: Record<ContratoStatus, string> = {
  ATIVO: 'bg-green-500/15 text-green-400 border-green-500/30',
  SUSPENSO: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  ENCERRADO: 'bg-slate-500/15 text-slate-300 border-slate-500/30',
};

interface ContratoForm {
  clienteId: string;
  numero: string;
  descricao: string;
  modeloCobranca: ModeloCobranca;
  valorMensal: string;
  dataInicio: string;
  dataFim: string;
  sla: string;
  status: ContratoStatus;
}

function formVazio(): ContratoForm {
  return {
    clienteId: '',
    numero: '',
    descricao: '',
    modeloCobranca: 'POSICAO',
    valorMensal: '',
    dataInicio: new Date().toISOString().slice(0, 10),
    dataFim: '',
    sla: '',
    status: 'ATIVO',
  };
}

export default function Contratos() {
  const { hasAnyRole } = useAuth();
  const { showToast } = useToast();
  const confirmAction = useConfirm();
  const { data: contratos = [], isLoading } = useContratos();
  const { data: clientes = [] } = useClientes();
  const createMutation = useCreateContrato();
  const updateMutation = useUpdateContrato();
  const deleteMutation = useDeleteContrato();

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Contrato | null>(null);
  const [form, setForm] = useState<ContratoForm>(formVazio());

  const canWrite = hasAnyRole('ADMIN', 'FINANCEIRO');
  const canDelete = hasAnyRole('ADMIN', 'TI');

  const clientesPorId = useMemo(
    () => new Map(clientes.map((cliente) => [cliente.id, cliente.razaoSocial])),
    [clientes]
  );

  const sp = useSearchAndPagination(contratos, ['numero', 'clienteNome', 'descricao'], 10);

  function abrirModal(contrato?: Contrato) {
    if (contrato) {
      setEditing(contrato);
      setForm({
        clienteId: contrato.clienteId,
        numero: contrato.numero,
        descricao: contrato.descricao ?? '',
        modeloCobranca: contrato.modeloCobranca,
        valorMensal: String(contrato.valorMensal ?? ''),
        dataInicio: contrato.dataInicio,
        dataFim: contrato.dataFim ?? '',
        sla: contrato.sla ?? '',
        status: contrato.status,
      });
    } else {
      setEditing(null);
      setForm(formVazio());
    }
    setModalOpen(true);
  }

  function fecharModal() {
    setModalOpen(false);
  }

  async function salvar(event: React.FormEvent) {
    event.preventDefault();
    try {
      const payload = {
        clienteId: form.clienteId,
        numero: form.numero,
        descricao: form.descricao,
        modeloCobranca: form.modeloCobranca,
        valorMensal: Number(form.valorMensal || 0),
        dataInicio: form.dataInicio,
        dataFim: form.dataFim || undefined,
        sla: form.sla,
        status: form.status,
      };

      if (editing) {
        await updateMutation.mutateAsync({ id: editing.id, payload });
        showToast('Contrato atualizado!', 'success');
      } else {
        await createMutation.mutateAsync(payload);
        showToast('Contrato cadastrado!', 'success');
      }
      fecharModal();
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao salvar contrato.'), 'error');
    }
  }

  async function excluir(contrato: Contrato) {
    const confirmado = await confirmAction({
      title: 'Excluir contrato',
      message: `Deseja excluir o contrato ${contrato.numero}? Contratos com campanhas não podem ser removidos.`,
      confirmText: 'Excluir',
      variant: 'danger',
    });
    if (!confirmado) return;
    try {
      await deleteMutation.mutateAsync(contrato.id);
      showToast('Contrato excluído.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao excluir contrato.'), 'error');
    }
  }

  if (isLoading) {
    return <PageLoading text="Carregando contratos..." />;
  }

  return (
    <CrudLayout
      title="Contratos"
      onAdd={canWrite ? () => abrirModal() : undefined}
      addText="Novo Contrato"
    >
      <p className="text-sm text-slate-400 mb-4">
        Condições comerciais por cliente. O valor mensal é a base da receita usada nos indicadores
        de rentabilidade por campanha.
      </p>

      {clientes.length === 0 && (
        <div className="mb-4 rounded-lg border border-amber-500/30 bg-amber-500/10 px-4 py-3 text-sm text-amber-200">
          Cadastre um cliente antes de criar contratos.
        </div>
      )}

      <SearchBar
        value={sp.search}
        onChange={sp.setSearch}
        placeholder="Buscar por número, cliente ou descrição..."
      />

      <div className="rounded-xl border border-slate-700 overflow-hidden mt-4">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-800 text-slate-400">
            <tr>
              <th className="px-4 py-3 font-medium">Contrato</th>
              <th className="px-4 py-3 font-medium">Cliente</th>
              <th className="px-4 py-3 font-medium">Cobrança</th>
              <th className="px-4 py-3 font-medium text-right">Valor mensal</th>
              <th className="px-4 py-3 font-medium">Vigência</th>
              <th className="px-4 py-3 font-medium">Status</th>
              <th className="px-4 py-3 font-medium w-24">Ações</th>
            </tr>
          </thead>
          <tbody>
            {sp.paginated.length === 0 && (
              <tr>
                <td colSpan={7} className="px-4 py-10 text-center text-slate-400">
                  Nenhum contrato cadastrado.
                </td>
              </tr>
            )}
            {sp.paginated.map((contrato) => (
              <tr key={contrato.id} className="border-t border-slate-700 hover:bg-slate-800/50">
                <td className="px-4 py-3">
                  <div className="font-medium text-white flex items-center gap-2">
                    <FileText className="w-4 h-4 text-cyan-400" />
                    {contrato.numero}
                  </div>
                  {contrato.descricao && (
                    <div className="text-xs text-slate-500">{contrato.descricao}</div>
                  )}
                </td>
                <td className="px-4 py-3 text-slate-300">
                  {clientesPorId.get(contrato.clienteId) ?? contrato.clienteNome}
                </td>
                <td className="px-4 py-3 text-slate-300">
                  {MODELO_LABEL[contrato.modeloCobranca]}
                </td>
                <td className="px-4 py-3 text-right font-medium text-emerald-400">
                  {fmtBRL(contrato.valorMensal)}
                </td>
                <td className="px-4 py-3 text-slate-400">
                  {fmtDate(contrato.dataInicio)} até {contrato.dataFim ? fmtDate(contrato.dataFim) : 'indeterminado'}
                </td>
                <td className="px-4 py-3">
                  <span className={`px-2 py-1 rounded border text-xs ${STATUS_STYLE[contrato.status]}`}>
                    {contrato.status}
                  </span>
                </td>
                <td className="px-4 py-3">
                  <div className="flex gap-1">
                    {canWrite && (
                      <button
                        onClick={() => abrirModal(contrato)}
                        className="p-2 rounded text-slate-400 hover:bg-slate-700 hover:text-white"
                        title="Editar"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                    {canDelete && (
                      <button
                        onClick={() => excluir(contrato)}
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
              <FileText className="w-5 h-5 text-cyan-400" />
              {editing ? 'Editar Contrato' : 'Novo Contrato'}
            </h2>

            <form onSubmit={salvar} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Cliente *</label>
                  <select
                    required
                    value={form.clienteId}
                    onChange={(e) => setForm({ ...form, clienteId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="">Selecione...</option>
                    {clientes.map((cliente) => (
                      <option key={cliente.id} value={cliente.id}>
                        {cliente.razaoSocial}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Número do contrato *</label>
                  <input
                    required
                    value={form.numero}
                    onChange={(e) => setForm({ ...form, numero: e.target.value })}
                    placeholder="CT-2026-001"
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Modelo de cobrança</label>
                  <select
                    value={form.modeloCobranca}
                    onChange={(e) =>
                      setForm({ ...form, modeloCobranca: e.target.value as ModeloCobranca })
                    }
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    {Object.entries(MODELO_LABEL).map(([valor, label]) => (
                      <option key={valor} value={valor}>
                        {label}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Valor mensal (R$) *</label>
                  <input
                    required
                    type="number"
                    min="0"
                    step="0.01"
                    value={form.valorMensal}
                    onChange={(e) => setForm({ ...form, valorMensal: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Início *</label>
                  <input
                    required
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
                <div>
                  <label className="block text-sm text-slate-400 mb-1">SLA</label>
                  <input
                    value={form.sla}
                    onChange={(e) => setForm({ ...form, sla: e.target.value })}
                    placeholder="Ex: 80% em até 20s"
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Status</label>
                  <select
                    value={form.status}
                    onChange={(e) =>
                      setForm({ ...form, status: e.target.value as ContratoStatus })
                    }
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="ATIVO">Ativo</option>
                    <option value="SUSPENSO">Suspenso</option>
                    <option value="ENCERRADO">Encerrado</option>
                  </select>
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
                  onClick={fecharModal}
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
                  {editing ? 'Salvar' : 'Cadastrar'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </CrudLayout>
  );
}
