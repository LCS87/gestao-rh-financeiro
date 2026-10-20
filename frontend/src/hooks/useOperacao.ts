import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../lib/api';
import type {
  AlocacaoEquipe,
  Campanha,
  CampanhaPayload,
  Cliente,
  ClientePayload,
  Contrato,
  ContratoPayload,
  Equipe,
  EquipePayload,
  Funcionario,
  IndicadorCampanha,
  OperacaoResumo,
} from '../types';

const keys = {
  clientes: ['clientes'] as const,
  contratos: ['contratos'] as const,
  campanhas: ['campanhas'] as const,
  equipes: ['equipes'] as const,
  alocacoes: (campanhaId?: string) => ['alocacoes', campanhaId] as const,
  alocacoesEquipe: (equipeId?: string) => ['alocacoes-equipe', equipeId] as const,
  resumo: ['operacao-resumo'] as const,
  indicadores: ['operacao-indicadores'] as const,
};

// ── Clientes ────────────────────────────────────────────

export function useClientes() {
  return useQuery<Cliente[]>({
    queryKey: keys.clientes,
    queryFn: async () => {
      const { data } = await api.get<Cliente[]>('/clientes');
      return data;
    },
  });
}

export function useCreateCliente() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: ClientePayload) => {
      const { data } = await api.post<Cliente>('/clientes', payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.clientes });
      qc.invalidateQueries({ queryKey: keys.resumo });
    },
  });
}

export function useUpdateCliente() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async ({ id, payload }: { id: string; payload: ClientePayload }) => {
      const { data } = await api.put<Cliente>(`/clientes/${id}`, payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.clientes });
      qc.invalidateQueries({ queryKey: keys.contratos });
      qc.invalidateQueries({ queryKey: keys.resumo });
    },
  });
}

export function useDeleteCliente() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: string) => {
      await api.delete(`/clientes/${id}`);
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.clientes });
      qc.invalidateQueries({ queryKey: keys.resumo });
    },
  });
}

// ── Contratos ───────────────────────────────────────────

export function useContratos() {
  return useQuery<Contrato[]>({
    queryKey: keys.contratos,
    queryFn: async () => {
      const { data } = await api.get<Contrato[]>('/contratos');
      return data;
    },
  });
}

export function useCreateContrato() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: ContratoPayload) => {
      const { data } = await api.post<Contrato>('/contratos', payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.contratos });
      qc.invalidateQueries({ queryKey: keys.clientes });
      qc.invalidateQueries({ queryKey: keys.resumo });
    },
  });
}

export function useUpdateContrato() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async ({ id, payload }: { id: string; payload: ContratoPayload }) => {
      const { data } = await api.put<Contrato>(`/contratos/${id}`, payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.contratos });
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: keys.indicadores });
      qc.invalidateQueries({ queryKey: keys.resumo });
    },
  });
}

export function useDeleteContrato() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: string) => {
      await api.delete(`/contratos/${id}`);
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.contratos });
      qc.invalidateQueries({ queryKey: keys.clientes });
      qc.invalidateQueries({ queryKey: keys.resumo });
    },
  });
}

// ── Campanhas ───────────────────────────────────────────

export function useCampanhas(enabled = true) {
  return useQuery<Campanha[]>({
    queryKey: keys.campanhas,
    queryFn: async () => {
      const { data } = await api.get<Campanha[]>('/operacao/campanhas');
      return data;
    },
    enabled,
  });
}

export function useCreateCampanha() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: CampanhaPayload) => {
      const { data } = await api.post<Campanha>('/operacao/campanhas', payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: keys.resumo });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

export function useUpdateCampanha() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async ({ id, payload }: { id: string; payload: CampanhaPayload }) => {
      const { data } = await api.put<Campanha>(`/operacao/campanhas/${id}`, payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: keys.resumo });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

export function useDeleteCampanha() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: string) => {
      await api.delete(`/operacao/campanhas/${id}`);
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: ['alocacoes'] });
      qc.invalidateQueries({ queryKey: keys.resumo });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

// ── Equipes e alocações ─────────────────────────────────

export function useEquipes() {
  return useQuery<Equipe[]>({
    queryKey: keys.equipes,
    queryFn: async () => {
      const { data } = await api.get<Equipe[]>('/rh/equipes');
      return data;
    },
  });
}

export function useCreateEquipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: EquipePayload) => {
      const { data } = await api.post<Equipe>('/rh/equipes', payload);
      return data;
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: keys.equipes }),
  });
}

export function useUpdateEquipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async ({ id, payload }: { id: string; payload: EquipePayload }) => {
      const { data } = await api.put<Equipe>(`/rh/equipes/${id}`, payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.equipes });
      qc.invalidateQueries({ queryKey: ['alocacoes'] });
      qc.invalidateQueries({ queryKey: ['alocacoes-equipe'] });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

export function useDeleteEquipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: string) => {
      await api.delete(`/rh/equipes/${id}`);
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: keys.equipes });
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: keys.resumo });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

export function useAlocacoes(campanhaId?: string) {
  return useQuery<AlocacaoEquipe[]>({
    queryKey: keys.alocacoes(campanhaId),
    queryFn: async () => {
      const { data } = await api.get<AlocacaoEquipe[]>(
        `/operacao/campanhas/${campanhaId}/equipes`
      );
      return data;
    },
    enabled: !!campanhaId,
  });
}

export function useCampanhasDaEquipe(equipeId?: string) {
  return useQuery<AlocacaoEquipe[]>({
    queryKey: keys.alocacoesEquipe(equipeId),
    queryFn: async () => {
      const { data } = await api.get<AlocacaoEquipe[]>(
        `/operacao/equipes/${equipeId}/campanhas`
      );
      return data;
    },
    enabled: !!equipeId,
  });
}

export function useAlocarEquipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: {
      campanhaId: string;
      equipeId: string;
      dataInicio: string;
      dataFim?: string;
    }) => {
      const { data } = await api.post<AlocacaoEquipe>('/operacao/campanhas/equipes', payload);
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['alocacoes'] });
      qc.invalidateQueries({ queryKey: ['alocacoes-equipe'] });
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: keys.resumo });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

export function useDesalocarEquipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async ({ campanhaId, equipeId }: { campanhaId: string; equipeId: string }) => {
      await api.delete(`/operacao/campanhas/${campanhaId}/equipes/${equipeId}`);
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['alocacoes'] });
      qc.invalidateQueries({ queryKey: ['alocacoes-equipe'] });
      qc.invalidateQueries({ queryKey: keys.campanhas });
      qc.invalidateQueries({ queryKey: keys.resumo });
      qc.invalidateQueries({ queryKey: keys.indicadores });
    },
  });
}

// ── Indicadores ─────────────────────────────────────────

export function useOperacaoResumo(enabled = true) {
  return useQuery<OperacaoResumo>({
    queryKey: keys.resumo,
    queryFn: async () => {
      const { data } = await api.get<OperacaoResumo>('/operacao/resumo');
      return data;
    },
    enabled,
  });
}

export function useIndicadoresCampanha() {
  return useQuery<IndicadorCampanha[]>({
    queryKey: keys.indicadores,
    queryFn: async () => {
      const { data } = await api.get<IndicadorCampanha[]>('/operacao/indicadores');
      return data;
    },
  });
}

// ── Apoio às telas de operação ──────────────────────────

export function useFuncionariosOperacao() {
  return useQuery<Funcionario[]>({
    queryKey: ['funcionarios-operacao'],
    queryFn: async () => {
      const { data } = await api.get<Funcionario[]>('/rh/funcionarios');
      return data;
    },
    retry: false,
  });
}

export function useDepartamentosOperacao() {
  return useQuery<{ id: string; nome: string }[]>({
    queryKey: ['departamentos-operacao'],
    queryFn: async () => {
      const { data } = await api.get<{ id: string; nome: string }[]>('/rh/departamentos');
      return data;
    },
    retry: false,
  });
}
