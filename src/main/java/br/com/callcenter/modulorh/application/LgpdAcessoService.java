package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.lgpd.LgpdMascaramento;
import br.com.callcenter.modulorh.api.dto.FuncionarioResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Decide o nível de detalhe dos dados pessoais devolvidos pela API conforme o
 * perfil autenticado. Apenas ADMIN e RH têm acesso integral ao cadastro;
 * demais perfis recebem documentos e dados bancários mascarados.
 */
@Component
public class LgpdAcessoService {

    public FuncionarioResponse mascararSeNecessario(FuncionarioResponse response) {
        if (podeVerDadosSensiveis()) {
            return response;
        }
        return response.toBuilder()
                .cpf(LgpdMascaramento.documento(response.getCpf()))
                .rg(LgpdMascaramento.documento(response.getRg()))
                .pis(LgpdMascaramento.documento(response.getPis()))
                .tituloEleitor(LgpdMascaramento.documento(response.getTituloEleitor()))
                .cnh(LgpdMascaramento.documento(response.getCnh()))
                .banco(LgpdMascaramento.ocultar(response.getBanco()))
                .agencia(LgpdMascaramento.agencia(response.getAgencia()))
                .conta(LgpdMascaramento.conta(response.getConta()))
                .chavePix(LgpdMascaramento.chavePix(response.getChavePix()))
                .deficiencia(LgpdMascaramento.ocultar(response.getDeficiencia()))
                .planoSaude(LgpdMascaramento.ocultar(response.getPlanoSaude()))
                .restricaoAlimentar(LgpdMascaramento.ocultar(response.getRestricaoAlimentar()))
                .build();
    }

    public boolean podeVerDadosSensiveis() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_ADMIN".equals(role) || "ROLE_RH".equals(role)) {
                return true;
            }
        }
        return false;
    }
}
