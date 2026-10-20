import axios from 'axios';

const brl = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

/** Formata um valor monetário em BRL (pt-BR). Null/undefined viram R$ 0,00. */
export function formatBRL(valor?: number | null): string {
  return brl.format(valor ?? 0);
}

/** Calcula o líquido da folha: proventos - descontos (nunca negativo por padrão). */
export function calcularLiquido(proventos?: number | null, descontos?: number | null): number {
  const liq = (proventos ?? 0) - (descontos ?? 0);
  return Math.round(liq * 100) / 100;
}

/** Percentual de horas extras sobre horas normais (0 quando não há horas normais). */
export function percentualHorasExtras(horasNormais: number, horasExtras: number): number {
  if (!horasNormais || horasNormais <= 0) return 0;
  return Math.round((horasExtras / horasNormais) * 1000) / 10;
}

// ── Helpers de apresentação para Operação/Comercial ─────

/** Igual a formatBRL, mas mostra "—" quando o valor não existe. */
export function fmtBRL(valor?: number | null): string {
  if (valor == null || Number.isNaN(Number(valor))) {
    return '—';
  }
  return brl.format(Number(valor));
}

export function fmtPct(valor?: number | null): string {
  if (valor == null || Number.isNaN(Number(valor))) {
    return '—';
  }
  return `${Number(valor).toFixed(1)}%`;
}

export function fmtDate(valor?: string | null): string {
  if (!valor) {
    return '—';
  }
  const [ano, mes, dia] = valor.slice(0, 10).split('-');
  return dia && mes && ano ? `${dia}/${mes}/${ano}` : valor;
}

export function fmtNumber(valor?: number | null): string {
  return valor == null ? '—' : Number(valor).toLocaleString('pt-BR');
}

/** Extrai uma mensagem legível de erros HTTP (string, mapa de validação ou rede). */
export function apiErrorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;
    if (typeof data === 'string' && data.trim()) {
      return data;
    }
    if (data && typeof data === 'object') {
      const mensagens = Object.values(data as Record<string, unknown>)
        .filter((valor): valor is string => typeof valor === 'string');
      if (mensagens.length > 0) {
        return mensagens.join(' ');
      }
    }
    if (!error.response) {
      return 'Não foi possível conectar ao servidor.';
    }
  }
  return fallback;
}
