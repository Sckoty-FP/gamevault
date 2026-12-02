package com.eliasb.gamevault.demo.catalogo;

import com.eliasb.gamevault.demo.catalogo.dto.EstudioCreateDTO;
import com.eliasb.gamevault.demo.catalogo.dto.EstudioRankingConPosicionDTO;
import com.eliasb.gamevault.demo.catalogo.dto.EstudioRankingDTO;
import com.eliasb.gamevault.demo.catalogo.dto.EstudioResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service                            // [4.1]
@RequiredArgsConstructor            // [4.1] Lombok crea el constructor con los campos final
public class EstudioService {
    private final EstudioRepository estudioRepository;      // [4.2] solo este: Estudio es el lado "uno", no depende de nadie
    @Transactional(readOnly = true)                   // [4.3] solo lee readOnly en todos los FindById y find ALl los GET.
    public EstudioResponseDTO findById(Long id) {
        return estudioRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));
    }
    @Transactional(readOnly = true)             // con esto indicamos a sprint readyOnly que no hay transacciones, solo lectura
    public List<EstudioResponseDTO> findAll() {
        return estudioRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }
    @Transactional                                               // [4.4] crear
    public EstudioResponseDTO create(EstudioCreateDTO dto) {
        Estudio estudio = new Estudio();
        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());
        return mapToDTO(estudioRepository.save(estudio));
    }
    @Transactional
    public EstudioResponseDTO update(Long id, EstudioCreateDTO dto) {
        Estudio estudio = estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));
        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());
        return mapToDTO(estudioRepository.save(estudio));
    }
    @Transactional
    public void delete(Long id) {
        if (!estudioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado");
        }
        estudioRepository.deleteById(id);
    }
    private EstudioResponseDTO mapToDTO(Estudio e) {
        return new EstudioResponseDTO(
                e.getId(), e.getNombre(), e.getPais()
        );
    }
    @Transactional(readOnly = true)
    public List<EstudioRankingDTO> obtenerRanking() {
        return estudioRepository.rankingPorNumeroDeVideojuegos()
                .stream()
                .map(e -> new EstudioRankingDTO(e.getNombre(), e.getVideojuegos().size()))
                .toList();
    }
    @Transactional(readOnly = true)
    public List<EstudioRankingConPosicionDTO> obtenerRankingConPosicion() {
        return estudioRepository.rankingConPosicion().stream()
                        .map(fila -> new EstudioRankingConPosicionDTO(
                                (String) fila[1],
                                ((Number) fila[4]).intValue(),
                                ((Number) fila[3]).intValue()
                        ))
                .toList();
    }
}
