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

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EnderecoRepository enderecoRepository;
    private final TelefoneRepository telefoneRepository;


    public UsuarioDTO salvaUsuario(UsuarioDTO usuarioDTO){
        emailExiste(usuarioDTO.getEmail());
        usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
    }
    public  void emailExiste(String email){
        try {
            boolean existe = verificaEmailExistente(email);
            if (existe){
                throw new ConflicException("Email ja cadastrado" + email);
            }
        }catch (ConflicException e){
            throw new ConflicException("Email ja cadastrado" + e.getCause());
        }
    }

    public boolean verificaEmailExistente(String email){
        return usuarioRepository.existsByEmail(email);
    }


    public UsuarioDTO buscarUsuarioPorEmail(String email){
        try {

        return
                usuarioConverter.paraUsuarioDTO(
                usuarioRepository.findByEmail(email).orElseThrow(() ->
                        new ResourceNotFoundException("Não existe este email" + email))
                );
    } catch (ResourceNotFoundException e){
            throw new ResourceNotFoundException("Email nao encontrado" + email);
        }}

    public void deletaUsuarioPorEmail(String email){
        usuarioRepository.deleteByEmail(email);
    }

    public UsuarioDTO atualizarDadosUsuario(String token, UsuarioDTO dto){
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));
        dto.setSenha(dto.getSenha() != null ? passwordEncoder.encode(dto.getSenha()) : null);
        Usuario usuarioEntity = usuarioRepository.findByEmail(email).
                orElseThrow(() -> new RuntimeException("email nao localizado"));
        Usuario usuario = usuarioConverter.updateUsuario(dto, usuarioEntity);
        usuario.setSenha(passwordEncoder.encode(usuario.getPassword()));
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuarioEntity));
    }
    public EnderecoDTO atualizarEndereco(Long idEndereco, EnderecoDTO enderecoDto){
        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(
                () -> new RuntimeException("id nao localizado " + idEndereco));

        Endereco endereco = usuarioConverter.updateEndereco(enderecoDto, entity);
        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }
    public TelefoneDTO atualizarTelefone(Long idTelefone, TelefoneDTO telefoneDTO){
        Telefone entity = telefoneRepository.findById(idTelefone).orElseThrow(
                () -> new RuntimeException("id nao localizado " + idTelefone));

        Telefone telefone = usuarioConverter.updateTelefon(telefoneDTO, entity);
        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
    }
}
