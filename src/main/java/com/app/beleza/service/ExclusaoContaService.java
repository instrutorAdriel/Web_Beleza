package com.app.beleza.service;

import com.app.beleza.model.Modelo;
import com.app.beleza.model.Usuario;
import com.app.beleza.repository.AgendamentoRepository;
import com.app.beleza.repository.DepoimentoRepository;
import com.app.beleza.repository.ModeloRepository;
import com.app.beleza.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExclusaoContaService {

    @Autowired
    private DepoimentoRepository depoimentoRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private ModeloRepository modeloRepository;

    @Autowired
    private PasswordResetService passwordResetService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public boolean excluir(Usuario usuario, Modelo modelo) {
        if (modelo != null && agendamentoRepository.existsByModeloIdModelo(modelo.getIdModelo())) {
            return false;
        }

        depoimentoRepository.deleteByModeloUsuarioId(usuario.getId());
        //agendamentoRepository.deleteByUsuarioId(usuario.getId());
        if (modelo != null) {
            agendamentoRepository.deleteByModeloIdModelo(modelo.getIdModelo());
            modeloRepository.delete(modelo);
        }
        passwordResetService.removerTokensDoUsuario(usuario);
        usuarioRepository.delete(usuario);
        return true;
    }
}
