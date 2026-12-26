package com.example.demo.services.impl;
import com.example.demo.Entities.BancoEntity;
import com.example.demo.Entities.EscrituraEntity;
import com.example.demo.Entities.JugadorEntity;
import com.example.demo.Entities.PartidaEntity;
import com.example.demo.Entities.ServicioEntity;
import com.example.demo.Model.Enums.EstadoPartida;
import com.example.demo.Model.Escritura;
import com.example.demo.Model.Jugador;
import com.example.demo.Model.Partida;
import com.example.demo.Model.Servicio;
import com.example.demo.Repositories.EscrituraRepositoryJpa;
import com.example.demo.Repositories.JugadorRepositoryJpa;
import com.example.demo.Repositories.PartidaRepositoryJpa;
import com.example.demo.Repositories.ServicioRepositoryJpa;
import com.example.demo.dtos.PartidaDto;

import com.example.demo.services.PartidaService;

import org.hibernate.Hibernate;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PartidaServiceImpl implements PartidaService {

    private final PartidaRepositoryJpa partidaRepositoryJpa;
    private final ModelMapper modelMapper;
    private final JugadorRepositoryJpa jugadorRepositoryJpa;
    private final EscrituraRepositoryJpa escrituraRepositoryJpa;
    private final ServicioRepositoryJpa servicioRepositoryJpa;

    @Autowired
    public PartidaServiceImpl(PartidaRepositoryJpa partidaRepositoryJpa,
                              ModelMapper modelMapper,
                              JugadorRepositoryJpa jugadorRepositoryJpa,
                              ServicioRepositoryJpa servicioRepositoryJpa,
                              EscrituraRepositoryJpa escrituraRepositoryJpa) {
        this.partidaRepositoryJpa = partidaRepositoryJpa;
        this.modelMapper = modelMapper;
        this.jugadorRepositoryJpa = jugadorRepositoryJpa;
        this.servicioRepositoryJpa = servicioRepositoryJpa;
        this.escrituraRepositoryJpa = escrituraRepositoryJpa;
    }

    /**
     * Guarda la partida. La partida en memoria sigue siendo la misma: solo recibe los ids generados,
     * asi el tablero, los jugadores y sus propiedades conservan las referencias entre si.
     */
    @Transactional
    @Override
    public Partida savePartida(Partida partida) {
        PartidaEntity guardada = partidaRepositoryJpa.save(toEntity(partida));

        partida.setId(guardada.getId());
        partida.getBanco().setId(guardada.getBanco().getId());
        for (Jugador jugador : partida.getJugador()){
            // El peon es unico por jugador
            JugadorEntity jugadorEntity = guardada.getJugador().stream()
                    .filter(j -> j.getPeon() == jugador.getPeon()).findFirst().orElseThrow();
            jugador.setId(jugadorEntity.getId().intValue());
            for (Escritura escritura : jugador.getEscrituras()){
                EscrituraEntity escrituraEntity = jugadorEntity.getEscrituras().stream()
                        .filter(e -> Objects.equals(e.getPosicion(), escritura.getPosicion())).findFirst().orElseThrow();
                escritura.setId(escrituraEntity.getId().intValue());
            }
            for (Servicio servicio : jugador.getServicios()){
                ServicioEntity servicioEntity = jugadorEntity.getServicios().stream()
                        .filter(s -> Objects.equals(s.getPosicion(), servicio.getPosicion())).findFirst().orElseThrow();
                servicio.setId(servicioEntity.getId());
            }
        }
        return partida;
    }

    private PartidaEntity toEntity(Partida partida) {
        PartidaEntity entity = new PartidaEntity();
        entity.setId(idGuardado(partida.getId()));
        entity.setEstadoPartida(partida.getEstadoPartida());
        entity.setTipoPartida(partida.getTipoPartida());
        entity.setFechaCreacion(partida.getFechaCreacion());
        entity.setFechaFinalizacion(partida.getFechaFinalizacion());
        entity.setMontoVictoria(partida.getMontoVictoria());
        entity.setTurno(partida.getTurno());

        BancoEntity banco = new BancoEntity();
        banco.setId(idGuardado(partida.getBanco().getId()));
        banco.setCantidadChacras(partida.getBanco().getCantidadChacras());
        banco.setCantidadEstancias(partida.getBanco().getCantidadEstancias());
        banco.setCantidadPropiedades(partida.getBanco().getCantidadPropiedades());
        entity.setBanco(banco);

        List<JugadorEntity> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getJugador()){
            JugadorEntity jugadorEntity = toEntity(jugador);
            jugadorEntity.setPartida(entity);
            jugadores.add(jugadorEntity);
        }
        entity.setJugador(jugadores);
        return entity;
    }

    private JugadorEntity toEntity(Jugador jugador) {
        JugadorEntity entity = new JugadorEntity();
        entity.setId(jugador.getId() == null ? null : jugador.getId().longValue());
        entity.setNombre(jugador.getNombre());
        entity.setPeon(jugador.getPeon());
        entity.setPerfilEnum(jugador.getPerfilEnum());
        entity.setEstado(jugador.getEstado());
        entity.setTurnoRetenido(jugador.getTurnoRetenido());
        entity.setTurno(jugador.getTurno());
        entity.setCuenta(jugador.getCuenta());
        entity.setBot(jugador.getBot());
        entity.setPosicion(jugador.getPosicion());
        entity.setCartaSalida(jugador.getSalirComisaria() == null ? null : jugador.getSalirComisaria().getTipo());

        List<EscrituraEntity> escrituras = new ArrayList<>();
        for (Escritura escritura : jugador.getEscrituras()){
            EscrituraEntity escrituraEntity = new EscrituraEntity();
            escrituraEntity.setId(escritura.getId() == null ? null : escritura.getId().longValue());
            escrituraEntity.setEstadoHipoteca(escritura.isEstadoHipoteca());
            escrituraEntity.setCantEstancias(escritura.getCantEstancias());
            escrituraEntity.setCantChacras(escritura.getCantChacras());
            escrituraEntity.setPosicion(escritura.getPosicion());
            escrituraEntity.setDuenio(entity);
            escrituras.add(escrituraEntity);
        }
        entity.setEscrituras(escrituras);

        List<ServicioEntity> servicios = new ArrayList<>();
        for (Servicio servicio : jugador.getServicios()){
            ServicioEntity servicioEntity = new ServicioEntity();
            servicioEntity.setId(servicio.getId());
            servicioEntity.setPosicion(servicio.getPosicion());
            servicioEntity.setDuenio(entity);
            servicios.add(servicioEntity);
        }
        entity.setServicios(servicios);
        return entity;
    }

    /**
     * En memoria, el id 0 significa que todavia no se guardo
     */
    private Long idGuardado(Long id) {
        return id == null || id == 0 ? null : id;
    }


    @Override
    public Partida getPartidaById(Long idGame) {
        Optional<PartidaEntity> partidaEntity = partidaRepositoryJpa.findById(idGame);
        if (partidaEntity.isEmpty()) {
            throw new RuntimeException("No se encontro la partida");
        }
        Partida partida = new Partida();
        partida.reiniciarDatos(); // Tablero y banco nuevos, compartidos con los perfiles de los bots
        partida.setId(partidaEntity.get().getId());
        partida.setTipoPartida(partidaEntity.get().getTipoPartida());
        partida.setEstadoPartida(partidaEntity.get().getEstadoPartida());
        partida.setFechaCreacion(partidaEntity.get().getFechaCreacion());
        partida.setMontoVictoria(partidaEntity.get().getMontoVictoria());
        List<JugadorEntity> jugadorEntities = jugadorRepositoryJpa.findByPartidaOrderByTurnoDescIdAsc(partidaEntity.get());
        for (JugadorEntity jugadorEntity : jugadorEntities){
            Jugador jugador = getJugador(jugadorEntity);
            if (jugadorEntity.getCartaSalida() != null){
                jugador.setSalirComisaria(partida.getTable().retirarCartaSalida(jugadorEntity.getCartaSalida()));
            }
            partida.getJugador().add(jugador);
        }
        partida.setTurno(partidaEntity.get().getTurno());
        for (Jugador jugador : partida.getJugador()){
            List<Escritura> escriturasModificadas = new ArrayList<>();
            List<Servicio> serviciosModificados = new ArrayList<>();
            for (Escritura escritura : jugador.getEscrituras()){
                Escritura obj =(Escritura) partida.getTable().getCasilleros().stream().filter(m-> Objects.equals(m.getPosicion(),escritura.getPosicion())).findFirst().get();
                obj.setDuenio(escritura.getDuenio());
                obj.setEstadoHipoteca(escritura.isEstadoHipoteca());
                obj.setCantEstancias(escritura.getCantEstancias());
                obj.setCantChacras(escritura.getCantChacras());
                obj.setId(escritura.getId());
                escriturasModificadas.add(obj);
            }
            jugador.setEscrituras(escriturasModificadas);
            for (Servicio servicio : jugador.getServicios()){
                Servicio obj = (Servicio) partida.getTable().getCasilleros().stream().filter(m-> Objects.equals(m.getPosicion(),servicio.getPosicion())).findFirst().get();
                obj.setDuenio(servicio.getDuenio());
                obj.setId(servicio.getId());
                serviciosModificados.add(obj);
            }
            jugador.setServicios(serviciosModificados);
            if (jugador.getPerfil() != null) {
                jugador.getPerfil().restaurarContadores(jugador);
            }
        }
        partida.getBanco().setCantidadPropiedades(partidaEntity.get().getBanco().getCantidadPropiedades());
        partida.getBanco().setCantidadChacras(partidaEntity.get().getBanco().getCantidadChacras());
        partida.getBanco().setCantidadEstancias(partidaEntity.get().getBanco().getCantidadEstancias());
        partida.getBanco().setId(partidaEntity.get().getBanco().getId());
        return  partida;
    }
    private Jugador getJugador(JugadorEntity jugadorEntity){
        Jugador jugador = new Jugador();
        jugador.setId(jugadorEntity.getId().intValue());
        jugador.setNombre(jugadorEntity.getNombre());
        jugador.setPeon(jugadorEntity.getPeon());
        jugador.setPerfilEnum(jugadorEntity.getPerfilEnum());
        jugador.setEstado(jugadorEntity.getEstado());
        jugador.setTurnoRetenido(jugadorEntity.getTurnoRetenido());
        jugador.setCuenta(jugadorEntity.getCuenta());
        jugador.setBot(jugadorEntity.isBot());
        jugador.setPosicion(jugadorEntity.getPosicion());
        jugador.getServicios().addAll(getServicios(jugadorEntity,jugador));
        jugador.getEscrituras().addAll(getEscrituras(jugadorEntity,jugador));
        jugador.setTurno(jugadorEntity.getTurno());
        return jugador;
    }
    private List<Servicio> getServicios(JugadorEntity jugadorEntity, Jugador jugador){
        List<Servicio> servicios = new ArrayList<>();
        List<ServicioEntity> servicioEntities = servicioRepositoryJpa.findByDuenio(jugadorEntity);
        for (ServicioEntity servicioEntity: servicioEntities){
            Servicio servicio = new Servicio();
            servicio.setId(servicioEntity.getId());
            servicio.setPosicion(servicioEntity.getPosicion());
            servicio.setDuenio(jugador);
            servicios.add(servicio);
        }
        return servicios;
    }
    private List<Escritura> getEscrituras(JugadorEntity jugadorEntity, Jugador jugador){
        List<Escritura> escrituras = new ArrayList<>();
        List<EscrituraEntity> escrituraEntities = escrituraRepositoryJpa.findByDuenio(jugadorEntity);
        for (EscrituraEntity escrituraEntity: escrituraEntities){
            Escritura escritura = new Escritura();
            escritura.setId(escrituraEntity.getId().intValue());
            escritura.setEstadoHipoteca(escrituraEntity.isEstadoHipoteca());
            escritura.setCantEstancias(escrituraEntity.getCantEstancias());
            escritura.setCantChacras(escrituraEntity.getCantChacras());
            escritura.setPosicion(escrituraEntity.getPosicion());
            escritura.setDuenio(jugador);
            escrituras.add(escritura);
        }
        return escrituras;
    }
    /**
     * Metodo que retorna las partidas diponibles
     * @return Lista de Partida, si no encuentra partidas disponibles, la lista esta vacia
     */
    @Override
    public List<PartidaDto> getAllPartidasInGame() {
        return getPartidasByEstado(EstadoPartida.ENJUEGO);
    }

    /**
     * Metodo que busca las partidas por estado
     * @param estadoPartida Estado por el cual se va filtrar
     * @return Lista de Partida, en caso de no haber resultados, la lista esta vacia
     */
    private List<PartidaDto> getPartidasByEstado(EstadoPartida estadoPartida) {
        List<PartidaEntity> optPartidas = partidaRepositoryJpa.
                findPartidaEntitiesByestadoPartida(estadoPartida);

        List<PartidaDto> partidaList = new ArrayList<>();
        if (Objects.nonNull(optPartidas)) {
            for (PartidaEntity partidaEntity : optPartidas) {
                partidaList.add(modelMapper.map(partidaEntity, PartidaDto.class));
            }
        }
        return partidaList;
    }
}
