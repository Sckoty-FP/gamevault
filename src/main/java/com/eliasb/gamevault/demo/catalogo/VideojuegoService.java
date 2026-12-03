package com.eliasb.gamevault.demo.catalogo;

import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoCreateDTO;
import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoFiltroDTO;
import com.eliasb.gamevault.demo.catalogo.dto.VideojuegoResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Pageable;

import java.util.List;


@Service                                          // [4.1] clase de lógica de negocio
@RequiredArgsConstructor                            // [4.1] Lombok crea el constructor, Spring inyecta los repository
public class VideojuegoService {
    private final VideojuegoRepository videojuegoRepository;        // [4.2] inyección: Spring lo crea y lo entrega por el constructor
    private final EstudioRepository estudioRepository;              // [4.2] también el del padre (FK): hay que buscar el estudio antes de guardar el juego

    @Transactional(readOnly = true)                //FindByID o FinedAll solo leeran.
    public VideojuegoResponseDTO findById(Long id) {
        return videojuegoRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado"));
    }


    @Transactional               //Modifica Algo                         // [4.3] solo lee
    public VideojuegoResponseDTO create(VideojuegoCreateDTO dto) {          // [4.4] crear
        Estudio estudio = estudioRepository
                .findById(dto.estudioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));
        Videojuego videojuego = new Videojuego();
        videojuego.setTitulo(dto.titulo());                                    // [4.4] busca el padre
        videojuego.setPrecio(dto.precio());
        videojuego.setFechaLanzamiento(dto.fechaLanzamiento());
        videojuego.setEstudio(estudio);                                            // [4.4] enlaza con el padre
        videojuego.setDetallesPlataforma(dto.detallesPlataforma());
        return mapToDTO(videojuegoRepository.save(videojuego));                // [4.4] IMPORTANTE EL "SAVE" no create
    }

    @Transactional
    public VideojuegoResponseDTO update(Long id,
                                        VideojuegoCreateDTO dto) {
        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado"));
        Estudio estudio = estudioRepository
                .findById(dto.estudioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));
        videojuego.setTitulo(dto.titulo());
        videojuego.setPrecio(dto.precio());
        videojuego.setFechaLanzamiento(dto.fechaLanzamiento());
        videojuego.setEstudio(estudio);
        videojuego.setDetallesPlataforma(dto.detallesPlataforma());
        return mapToDTO(videojuegoRepository.save(videojuego));                // IMPORTANTE EL "SAVE" no create
    }

    @Transactional                                                    // [4.6] borrar
    public void delete(Long id) {                                       // siempre void delete.
        if (!videojuegoRepository.existsById(id)) {                     // [4.6] 404 si no existe
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "VideoJuego no encontrado");
        }
        videojuegoRepository.deleteById(id);
    }

    private VideojuegoResponseDTO mapToDTO(Videojuego v) {          // [4.7] entidad -> DTO de respuesta
        return new VideojuegoResponseDTO(
                v.getId(), v.getTitulo(), v.getPrecio(), v.getFechaLanzamiento(), v.getEstudio().getNombre(), v.getDetallesPlataforma()
        );
    }

    @Transactional(readOnly = true)
    public Page<VideojuegoResponseDTO> findAllPaginated(VideojuegoFiltroDTO filtro, Pageable pageable) {
        Specification<Videojuego> spec = Specification
                .where(VideojuegoSpecifications.tituloContiene(filtro.titulo()))
                .and(VideojuegoSpecifications.precioMayorOIgualA(filtro.precioMin()))
                .and(VideojuegoSpecifications.precioMenorOIgualA(filtro.precioMax()))
                .and(VideojuegoSpecifications.perteneceAlEstudio(filtro.estudioId()))
                .and(VideojuegoSpecifications.disponibleEnPlataforma(filtro.plataforma()))
                .and(VideojuegoSpecifications.conIdAppSwitch(filtro.idAppSwitch()))
                .and(VideojuegoSpecifications.lanzadoDesde(filtro.fechaDesde()));

        return videojuegoRepository.findAll(spec, pageable)
                .map(this::mapToDTO);
    }
    // .and(VideojuegoSpecifications.lanzadoDesde(filtro.fechaDesde()))
    //                                  ^ nombre del método     ^ campo del DTO de filtro

    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorEstudio(String nombreEstudio) {
        return videojuegoRepository.buscarPorNombreDeEstudio(nombreEstudio).stream()
                .map(this::mapToDTO)
                .toList();
    }
    @Transactional
    public int aplicarDescuento(Long estudioId) {
        return videojuegoRepository.aplicarDescuento(estudioId);
    }
    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorPlataformaNativo(String plataforma) {
        return videojuegoRepository.buscarPorPlataformaNativo(plataforma).stream()
                .map(this::mapToDTO)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorIdAppSwitchNativo(String idApp) {
        return videojuegoRepository.buscarPorIdAppSwitchNativo(idApp).stream()
                .map(this::mapToDTO)
                .toList();
    }
}
