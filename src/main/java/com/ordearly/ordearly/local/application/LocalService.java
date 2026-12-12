package com.ordearly.ordearly.local.application;

import com.ordearly.ordearly.catalogo.domain.InventarioLocal;
import com.ordearly.ordearly.catalogo.domain.InventarioLocalRepository;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.ProductoRepository;
import com.ordearly.ordearly.local.domain.Local;
import com.ordearly.ordearly.local.domain.LocalRepository;
import com.ordearly.ordearly.local.dto.LocalRequest;
import com.ordearly.ordearly.local.dto.LocalResponse;
import com.ordearly.ordearly.usuario.application.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class LocalService {
    private final LocalRepository localRepository;
    private final UsuarioService usuarioService;
    private final ProductoRepository productoRepository;
    private final InventarioLocalRepository inventarioRepository;

    public LocalService(LocalRepository localRepository, UsuarioService usuarioService,
            ProductoRepository productoRepository, InventarioLocalRepository inventarioRepository) {
        this.localRepository = localRepository;
        this.usuarioService = usuarioService;
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<LocalResponse> listar(String username) {
        Long empresaId = usuarioService.buscarPorUsername(username).getEmpresa().getId();
        return localRepository.findByEmpresaIdOrderByNombreAsc(empresaId).stream()
                .map(LocalResponse::from).toList();
    }

    @Transactional
    public LocalResponse crear(String username, LocalRequest request) {
        var empresa = usuarioService.buscarPorUsername(username).getEmpresa();
        String nombre = request.nombre().trim();
        if (localRepository.existsByEmpresaIdAndNombreIgnoreCase(empresa.getId(), nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un local con ese nombre");
        }
        Local local = localRepository.save(new Local(empresa, nombre));
        List<InventarioLocal> inventarios = productoRepository.findByEmpresaIdOrderByCategoriaAscNombreAsc(empresa.getId())
                .stream().map(producto -> new InventarioLocal(local, producto, null, false)).toList();
        inventarioRepository.saveAll(inventarios);
        return LocalResponse.from(local);
    }

    @Transactional
    public LocalResponse actualizar(String username, Long localId, LocalRequest request) {
        Long empresaId = usuarioService.buscarPorUsername(username).getEmpresa().getId();
        Local local = localRepository.findByIdAndEmpresaId(localId, empresaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local no encontrado"));
        String nombre = request.nombre().trim();
        if (localRepository.existsByEmpresaIdAndNombreIgnoreCase(empresaId, nombre)
                && !local.getNombre().equalsIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un local con ese nombre");
        }
        local.renombrar(nombre);
        if (Boolean.FALSE.equals(request.activo()) && local.isActivo()
                && localRepository.countByEmpresaIdAndActivoTrue(empresaId) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La empresa debe tener al menos un local activo");
        }
        if (request.activo() != null) {
            local.cambiarEstado(request.activo());
        }
        return LocalResponse.from(local);
    }
}
