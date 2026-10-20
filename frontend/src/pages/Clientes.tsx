import { useState } from 'react';
import { Building2, Pencil, Plus, Trash2 } from 'lucide-react';
import CrudLayout from '../components/CrudLayout';
import { PageLoading } from '../components/Layout';
import { SearchBar, Pagination, useSearchAndPagination } from '../components/SearchPagination';
import { useConfirm } from '../components/ConfirmDialog';
import { useToast } from '../components/Toast';
import { useAuth } from '../contexts/AuthContext';
import {
  useClientes,
  useCreateCliente,
  useDeleteCliente,
  useUpdateCliente,
} from '../hooks/useOperacao';
import { apiErrorMessage, fmtDate } from '../lib/format';
import type { Cliente, ClientePayload, ClienteStatus } from '../types';

const FORM_VAZIO: ClientePayload = {
  razaoSocial: '',
  nomeFantasia: '',
  cnpj: '',
  email: '',
  telefone: '',
  contatoResponsavel: '',
  status: 'ATIVO',
  observacoes: '',
};

const STATUS_STYLE: Record<ClienteStatus, string> = {
  ATIVO: 'bg-green-500/15 text-green-400 border-green-500/30',
  INATIVO: 'bg-slate-500/15 text-slate-300 border-slate-500/30',
  PROSPECTO: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
};

const STATUS_LABEL: Record<ClienteStatus, string> = {
  ATIVO: 'Ativo',
  INATIVO: 'Inativo',
  PROSPECTO: 'Prospecto',
};

export default function Clientes() {
  const { hasAnyRole } = useAuth();
  const { showToast } = useToast();
  const confirmAction = useConfirm();
  const { data: clientes = [], isLoading } = useClientes();
  const createMutation = useCreateCliente();
  const updateMutation = useUpdateCliente();
  const deleteMutation = useDeleteCliente();

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Cliente | null>(null);
  const [form, setForm] = useState<ClientePayload>(FORM_VAZIO);

  const canWrite = hasAnyRole('ADMIN', 'FINANCEIRO');
  const canDelete = hasAnyRole('ADMIN', 'TI');

  const sp = useSearchAndPagination(clientes, ['razaoSocial', 'nomeFantasia', 'cnpj'], 10);

  function abrirModal(cliente?: Cliente) {
    if (cliente) {
      setEditing(cliente);
      setForm({
        razaoSocial: cliente.razaoSocial,
        nomeFantasia: cliente.nomeFantasia ?? '',
        cnpj: cliente.cnpj,
        email: cliente.email ?? '',
        telefone: cliente.telefone ?? '',
        contatoResponsavel: cliente.contatoResponsavel ?? '',
        status: cliente.status,
        observacoes: cliente.observacoes ?? '',
      });
    } else {
      setEditing(null);
      setForm(FORM_VAZIO);
    }
    setModalOpen(true);
  }

  function fecharModal() {
    setModalOpen(false);
  }

  async function salvar(event: React.FormEvent) {
    event.preventDefault();
    try {
      if (editing) {
        await updateMutation.mutateAsync({ id: editing.id, payload: form });
        showToast('Cliente atualizado!', 'success');
      } else {
        await createMutation.mutateAsync(form);
        showToast('Cliente cadastrado!', 'success');
      }
      fecharModal();
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao salvar cliente.'), 'error');
    }
  }

  async function excluir(cliente: Cliente) {
    const confirmado = await confirmAction({
      title: 'Excluir cliente',
      message: `Deseja excluir "${cliente.razaoSocial}"? Clientes com contratos não podem ser removidos.`,
      confirmText: 'Excluir',
      variant: 'danger',
    });
    if (!confirmado) return;
    try {
      await deleteMutation.mutateAsync(cliente.id);
      showToast('Cliente excluído.', 'success');
    } catch (error) {
      showToast(apiErrorMessage(error, 'Erro ao excluir cliente.'), 'error');
    }
  }

  if (isLoading) {
    return <PageLoading text="Carregando clientes..." />;
  }

  return (
    <CrudLayout
      title="Clientes"
      onAdd={canWrite ? () => abrirModal() : undefined}
      addText="Novo Cliente"
    >
      <p className="text-sm text-slate-400 mb-4">
        Empresas que contratam a operação. O contrato e as campanhas ficam vinculados a este cadastro.
      </p>

      <SearchBar
        value={sp.search}
        onChange={sp.setSearch}
        placeholder="Buscar por razão social, nome fantasia ou CNPJ..."
      />

      <div className="rounded-xl border border-slate-700 overflow-hidden mt-4">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-800 text-slate-400">
            <tr>
              <th className="px-4 py-3 font-medium">Cliente</th>
              <th className="px-4 py-3 font-medium">CNPJ</th>
              <th className="px-4 py-3 font-medium">Contato</th>
              <th className="px-4 py-3 font-medium">Status</th>
              <th className="px-4 py-3 font-medium text-center">Contratos</th>
              <th className="px-4 py-3 font-medium">Cadastro</th>
              <th className="px-4 py-3 font-medium w-24">Ações</th>
            </tr>
          </thead>
          <tbody>
            {sp.paginated.length === 0 && (
              <tr>
                <td colSpan={7} className="px-4 py-10 text-center text-slate-400">
                  Nenhum cliente cadastrado. Comece cadastrando o cliente contratante.
                </td>
              </tr>
            )}
            {sp.paginated.map((cliente) => (
              <tr key={cliente.id} className="border-t border-slate-700 hover:bg-slate-800/50">
                <td className="px-4 py-3">
                  <div className="font-medium text-white">{cliente.razaoSocial}</div>
                  {cliente.nomeFantasia && (
                    <div className="text-xs text-slate-400">{cliente.nomeFantasia}</div>
                  )}
                </td>
                <td className="px-4 py-3 text-slate-300">{cliente.cnpj}</td>
                <td className="px-4 py-3 text-slate-300">
                  {cliente.contatoResponsavel || '—'}
                  {cliente.telefone && (
                    <div className="text-xs text-slate-500">{cliente.telefone}</div>
                  )}
                </td>
                <td className="px-4 py-3">
                  <span className={`px-2 py-1 rounded border text-xs ${STATUS_STYLE[cliente.status]}`}>
                    {STATUS_LABEL[cliente.status]}
                  </span>
                </td>
                <td className="px-4 py-3 text-center text-slate-300">{cliente.contratos}</td>
                <td className="px-4 py-3 text-slate-400">{fmtDate(cliente.createdAt)}</td>
                <td className="px-4 py-3">
                  <div className="flex gap-1">
                    {canWrite && (
                      <button
                        onClick={() => abrirModal(cliente)}
                        className="p-2 rounded text-slate-400 hover:bg-slate-700 hover:text-white"
                        title="Editar"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                    {canDelete && (
                      <button
                        onClick={() => excluir(cliente)}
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
              <Building2 className="w-5 h-5 text-blue-400" />
              {editing ? 'Editar Cliente' : 'Novo Cliente'}
            </h2>
            <form onSubmit={salvar} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="md:col-span-2">
                  <label className="block text-sm text-slate-400 mb-1">Razão social *</label>
                  <input
                    required
                    value={form.razaoSocial}
                    onChange={(e) => setForm({ ...form, razaoSocial: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Nome fantasia</label>
                  <input
                    value={form.nomeFantasia ?? ''}
                    onChange={(e) => setForm({ ...form, nomeFantasia: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">CNPJ *</label>
                  <input
                    required
                    value={form.cnpj}
                    onChange={(e) => setForm({ ...form, cnpj: e.target.value })}
                    placeholder="Somente números"
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">E-mail</label>
                  <input
                    type="email"
                    value={form.email ?? ''}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Telefone</label>
                  <input
                    value={form.telefone ?? ''}
                    onChange={(e) => setForm({ ...form, telefone: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Contato responsável</label>
                  <input
                    value={form.contatoResponsavel ?? ''}
                    onChange={(e) => setForm({ ...form, contatoResponsavel: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  />
                </div>
                <div>
                  <label className="block text-sm text-slate-400 mb-1">Status</label>
                  <select
                    value={form.status}
                    onChange={(e) =>
                      setForm({ ...form, status: e.target.value as ClienteStatus })
                    }
                    className="w-full px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-white"
                  >
                    <option value="ATIVO">Ativo</option>
                    <option value="PROSPECTO">Prospecto</option>
                    <option value="INATIVO">Inativo</option>
                  </select>
                </div>
                <div className="md:col-span-2">
                  <label className="block text-sm text-slate-400 mb-1">Observações</label>
                  <textarea
                    rows={3}
                    value={form.observacoes ?? ''}
                    onChange={(e) => setForm({ ...form, observacoes: e.target.value })}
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
