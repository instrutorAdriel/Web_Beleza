package com.app.beleza.controller;

import com.app.beleza.model.Usuario;
import com.app.beleza.model.enums.SituacaoAgendamento;
import com.app.beleza.repository.DepoimentoRepository;
import com.app.beleza.repository.InstrutorRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/adm")
public class AdmController {

    private static final long CACHE_TTL_MS = 30_000L; // 30 segundos

    @Autowired
    private DepoimentoRepository depoimentoRepository;

    @Autowired
    private InstrutorRepository instrutorRepository;

    private boolean isInstrutor(Usuario usuario, HttpSession session) {
        if (usuario == null) {
            return false;
        }

        Boolean cached = (Boolean) session.getAttribute("isInstrutorAdm");
        if (cached != null) {
            return cached;
        }

        boolean ehInstrutor = instrutorRepository.findByUsuario(usuario).isPresent();
        session.setAttribute("isInstrutorAdm", ehInstrutor);
        return ehInstrutor;
    }

    private Object[] obterTotaisDashboard(HttpSession session) {
        long agora = System.currentTimeMillis();
        Object[] totaisCache = (Object[]) session.getAttribute("admDashboardTotais");
        Long timestampCache = (Long) session.getAttribute("admDashboardTotaisTime");

        if (totaisCache != null && timestampCache != null && (agora - timestampCache) < CACHE_TTL_MS) {
            return totaisCache;
        }

        Object[] totais = depoimentoRepository.buscarTotaisDashboard().get(0);
        session.setAttribute("admDashboardTotais", totais);
        session.setAttribute("admDashboardTotaisTime", agora);
        return totais;
    }

    @GetMapping
    public String exibirPainelAdm(@RequestParam(required = false, defaultValue = "dashboard") String aba,
                                  @RequestParam(defaultValue = "0") int pagina,
                                  @RequestParam(defaultValue = "10") int tamanho,
                                  Model model,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        if (usuario == null) {
            return "redirect:/login";
        }

        if (!isInstrutor(usuario, session)) {
            redirectAttributes.addFlashAttribute("mensagemError", "Acesso restrito apenas para instrutores.");
            return "redirect:/";
        }

        if (pagina < 0) {
            pagina = 0;
        }

        model.addAttribute("tituloPagina", "Painel Administrativo - Senac");
        model.addAttribute("usuario", usuario);
        model.addAttribute("abaAtiva", aba);

        if ("dashboard".equals(aba)) {
            Object[] totais = obterTotaisDashboard(session);
            model.addAttribute("totalAgendamentos", totais[0]);
            model.addAttribute("totalUsuarios", totais[1]);
            model.addAttribute("totalServicos", totais[2]);
            model.addAttribute("totalDepoimentos", totais[3]);
        } else if ("depoimentos".equals(aba)) {
            Pageable pageable = PageRequest.of(pagina, tamanho);
            model.addAttribute("paginaDepoimentos",
                    depoimentoRepository.findBySituacaoAgendamento(SituacaoAgendamento.REALIZADO, pageable));
        }

        return "adm";
    }

    @PostMapping("/depoimento/{id}/aprovar")
    public String alternarAprovacaoDepoimento(@PathVariable Integer id,
                                              @RequestParam(defaultValue = "0") int pagina,
                                              HttpSession session,
                                              RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        if (usuario == null) {
            return "redirect:/login";
        }

        if (!isInstrutor(usuario, session)) {
            redirectAttributes.addFlashAttribute("mensagemError", "Acesso negado.");
            return "redirect:/";
        }

        depoimentoRepository.findById(id).ifPresentOrElse(dep -> {
            boolean jaAprovado = "APROVADO".equalsIgnoreCase(dep.getStatusModeracao());
            String novoStatus = jaAprovado ? "PENDENTE" : "APROVADO";
            dep.setStatusModeracao(novoStatus);
            depoimentoRepository.save(dep);

            String msg = "APROVADO".equals(novoStatus)
                    ? "Depoimento aprovado! Agora ele está visível na Home."
                    : "Depoimento ocultado da Home.";
            redirectAttributes.addFlashAttribute("mensagemSucesso", msg);
        }, () -> redirectAttributes.addFlashAttribute("mensagemError", "Depoimento não encontrado."));

        return "redirect:/adm?aba=depoimentos&pagina=" + pagina;
    }

    @PostMapping("/depoimento/{id}/excluir")
    public String excluirDepoimento(@PathVariable Integer id,
                                    @RequestParam(defaultValue = "0") int pagina,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        if (usuario == null) {
            return "redirect:/login";
        }

        if (!isInstrutor(usuario, session)) {
            redirectAttributes.addFlashAttribute("mensagemError", "Acesso negado.");
            return "redirect:/";
        }

        try {
            depoimentoRepository.deleteById(id);
            session.removeAttribute("admDashboardTotais"); // Atualiza os contadores na próxima visita ao Dashboard
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Depoimento removido com sucesso.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensagemError", "Depoimento não encontrado.");
        }

        return "redirect:/adm?aba=depoimentos&pagina=" + pagina;
    }
}