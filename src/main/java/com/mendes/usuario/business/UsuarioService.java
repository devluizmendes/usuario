package com.mendes.usuario.business;

import com.mendes.usuario.business.converter.UsuarioConverter;
import com.mendes.usuario.business.dto.EnderecoDTO;
import com.mendes.usuario.business.dto.TelefoneDTO;
import com.mendes.usuario.business.dto.UsuarioDTO;
import com.mendes.usuario.infrastructure.entity.Endereco;
import com.mendes.usuario.infrastructure.entity.Telefone;
import com.mendes.usuario.infrastructure.entity.Usuario;
import com.mendes.usuario.infrastructure.exceptions.ConflicException;
import com.mendes.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.mendes.usuario.infrastructure.repository.EnderecoRepository;
import com.mendes.usuario.infrastructure.repository.TelefoneRepository;
import com.mendes.usuario.infrastructure.repository.UsuarioRepository;
import com.mendes.usuario.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EnderecoRepository enderecoRepository;
    private final TelefoneRepository telefoneRepository;

    @Transactional
    public UsuarioDTO salvaUsuario(UsuarioDTO usuarioDTO) {
        emailExiste(usuarioDTO.getEmail());
        usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
    }

    public void emailExiste(String email) {
        if (verificaEmailExistente(email)) {
            throw new ConflicException("Email ja cadastrado: " + email);
        }
    }

    public boolean verificaEmailExistente(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public UsuarioDTO buscarUsuarioPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Email nao encontrado: " + email));
        return usuarioConverter.paraUsuarioDTO(usuario);
    }

    @Transactional
    public void deletaUsuarioPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
    }

    @Transactional
    public UsuarioDTO atualizarDadosUsuario(String token, UsuarioDTO dto) {
        String email = extrairEmail(token);
        Usuario usuarioEntity = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Email nao localizado: " + email));

        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            dto.setSenha(passwordEncoder.encode(dto.getSenha()));
        } else {
            dto.setSenha(null);
        }

        Usuario usuarioAtualizado = usuarioConverter.updateUsuario(dto, usuarioEntity);
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuarioAtualizado));
    }

    @Transactional
    public EnderecoDTO atualizarEndereco(Long idEndereco, EnderecoDTO enderecoDto) {
        Endereco entity = enderecoRepository.findById(idEndereco)
                .orElseThrow(() -> new ResourceNotFoundException("Id nao localizado: " + idEndereco));

        Endereco endereco = usuarioConverter.updateEndereco(enderecoDto, entity);
        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }

    @Transactional
    public TelefoneDTO atualizarTelefone(Long idTelefone, TelefoneDTO telefoneDTO) {
        Telefone entity = telefoneRepository.findById(idTelefone)
                .orElseThrow(() -> new ResourceNotFoundException("Id nao localizado: " + idTelefone));

        Telefone telefone = usuarioConverter.updateTelefone(telefoneDTO, entity);
        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
    }

    @Transactional
    public EnderecoDTO cadastraEndereco(String token, EnderecoDTO dto) {
        String email = extrairEmail(token);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Email nao localizado: " + email));

        Endereco endereco = usuarioConverter.paraEnderecoEntity(dto, usuario.getId());
        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }

    @Transactional
    public TelefoneDTO cadastraTelefone(String token, TelefoneDTO dto) {
        String email = extrairEmail(token);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Email nao localizado: " + email));

        Telefone telefone = usuarioConverter.paraTelefoneEntity(dto, usuario.getId());
        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
    }

    private String extrairEmail(String token) {
        String jwt = (token != null && token.startsWith("Bearer ")) ? token.substring(7) : token;
        return jwtUtil.extrairEmailDoToken(jwt);
    }
}
