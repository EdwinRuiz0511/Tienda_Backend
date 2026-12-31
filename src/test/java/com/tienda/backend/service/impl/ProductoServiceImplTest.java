package com.tienda.backend.service.impl;

import com.tienda.backend.dto.ProductosDTO;
import com.tienda.backend.entity.ProductosEntity;
import com.tienda.backend.entity.UsuarioEntity;
import com.tienda.backend.exception.RecursoDuplicadoException;
import com.tienda.backend.exception.RecursoEnUsoException;
import com.tienda.backend.exception.RecursoNoEncontradoException;
import com.tienda.backend.exception.SolicitudInvalidaException;
import com.tienda.backend.mapper.IProductoMapper;
import com.tienda.backend.repository.IDetalleFacturaRepository;
import com.tienda.backend.repository.IProductosRepository;
import com.tienda.backend.repository.IUsuarioRepository;
import com.tienda.backend.security.serviceSecurity.SecurityUtils;
import com.tienda.backend.service.ICargaCsvService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)                                                                                     // Activa Mockito antes de cada prueba
class ProductoServiceImplTest {

    @InjectMocks
    private ProductoServiceImpl productoService;                                                                        // Crea una instancia REAL de ProductoServiceImpl y le inyecta todos los mocks de abajo.

    @Mock
    private IProductosRepository iProductosRepository;                                                                  // Declara un repositorio falso (no toca base de datos)

    @Mock
    private IDetalleFacturaRepository iDetalleFacturaRepository;                                                        // Repositorio falso para contar/consultar detalles de factura.

    @Mock
    private IProductoMapper iProductoMapper;                                                                            // Mapper falso: convierte DTO ↔ Entity sin lógica real.

    @Mock
    private IUsuarioRepository iUsuarioRepository;                                                                      // Repositorio falso para buscar usuarios.

    @Mock
    private ICargaCsvService iCargaCsvService;                                                                          // Service falso para crear/marcar cargas CSV.

    @Mock
    private CsvProcesadorService csvProcesadorService;                                                                  // Service falso que procesa el CSV en segundo plano.

    @Mock
    private SecurityUtils securityUtils;                                                                                // Utilidad falsa para obtener el usuario autenticado.

    //--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    //Metodo: agregarProducto

    @Test                                                                                                               // Marca el método como una prueba unitaria
    void agregarProducto_cuandoNoExiste_guardaYRetornaElProducto() {                                                    // Nombre: metodo_cuando_resultado

        // PREPARAR: datos de entrada
        ProductosDTO dtoEntrada = new ProductosDTO();
        dtoEntrada.setNombreProducto("Arroz");
        dtoEntrada.setPrecio(new BigDecimal("4500.00"));
        dtoEntrada.setCategoria("Granos");

        // Entidad que se usará antes de guardar (sin ID)
        ProductosEntity entidadSinGuardar = new ProductosEntity();

        // Entidad que simularemos como ya guardada
        ProductosEntity entidadGuardada = new ProductosEntity();
        entidadGuardada.setIdProducto(1L);                                                                              // Le asignamos un ID ficticio (1) para simular que la BD lo generó

        // DTO que el mapper devolverá como respuesta final
        ProductosDTO dtoRespuesta = new ProductosDTO();
        dtoRespuesta.setIdProducto(1L);
        dtoRespuesta.setNombreProducto("Arroz");
        dtoRespuesta.setPrecio(new BigDecimal("4500.00"));
        dtoRespuesta.setCategoria("Granos");

        // PREPARAR: el guion de los actores
        when(iProductosRepository.findByNombreProducto("Arroz")).thenReturn(Optional.empty());                    // 1. Cuando busquen "Arroz", responde "no existe"
        when(iProductoMapper.toEntity(dtoEntrada)).thenReturn(entidadSinGuardar);                                       // 2. Cuando el mapper reciba dtoEntrada, devuelve entidadSinGuardar
        when(iProductosRepository.save(entidadSinGuardar)).thenReturn(entidadGuardada);                                 // 3. Cuando guarden entidadSinGuardar, devuelve entidadGuardada (con ID 1)
        when(iProductoMapper.toDTO(entidadGuardada)).thenReturn(dtoRespuesta);                                          // 4. Cuando el mapper reciba entidadGuardada, devuelve dtoRespuesta

        // EJECUTAR: Llamamos al método REAL del service; él ejecuta su lógica usando los mocks
        ProductosDTO resultado = productoService.agregarProducto(dtoEntrada);

        // VERIFICAR
        assertEquals(1L, resultado.getIdProducto());                                                            // El ID debe ser 1
        assertEquals("Arroz", resultado.getNombreProducto());                                                   // El nombre debe ser "Arroz"
        assertEquals(new BigDecimal("4500.00"), resultado.getPrecio());                                             // El precio debe ser 4500.00
        assertEquals("Granos", resultado.getCategoria());                                                       // La categoría debe ser "Granos"
        verify(iProductosRepository).save(entidadSinGuardar);                                                           // Verificamos que el service SÍ llamó a save con esa entidad
    }

    @Test
    void agregarProducto_cuandoYaExiste_lanzaRecursoDuplicadoYNoGuarda() {

        // PREPARAR: datos de entrada. Creamos el DTO que le pasaremos al servicio, simulando la petición que haría un usuario desde Postman.
        ProductosDTO dtoEntrada = new ProductosDTO();
        dtoEntrada.setNombreProducto("Arroz");
        dtoEntrada.setPrecio(new BigDecimal("4500.00"));
        dtoEntrada.setCategoria("Granos");

        // PREPARAR: el guion de los actores -> Le decimos al mock del repositorio qué debe responder cuando el servicio
        // le pregunte por "Arroz". Optional.of(new ProductosEntity()) = "SÍ encontré un producto" (es lo opuesto a Optional.empty(),
        // que significa "NO existe"). El contenido de la entidad no importa: solo que esté presente para que el service
        // entre al if (isPresent()) y lance la excepción.
        when(iProductosRepository.findByNombreProducto("Arroz")).thenReturn(Optional.of(new ProductosEntity()));

        // EJECUTAR Y VERIFICAR la exepcion assertThrows: Ejecuta la lambda () -> ... dentro de un try/catch y espera.
        // EXACTAMENTE una RecursoDuplicadoException (la que lanza el service en este camino). Si lanza esa, el test pasa
        // y nos devuelve la excepción en 'exception'. Si no lanza nada o lanza otra distinta, el test falla.
        RecursoDuplicadoException exception = assertThrows(RecursoDuplicadoException.class,
                () -> productoService.agregarProducto(dtoEntrada));

        // VERIFICAR el mensaje y que nunca se guardo nada
        assertTrue(exception.getMessage().contains("Arroz"));                                                           // Comprueba que el mensaje de la excepción menciona el producto. Usamos .contains("Arroz") y no comparación exacta para evitar problemas con acentos, símbolos (°) o cambios menores en el texto.
        verify(iProductosRepository, never()).save(any(ProductosEntity.class));                                         // verify(..., never()) = comprueba que el método save NUNCA se llamó. any(ProductosEntity.class) = "con cualquier entidad", no importa cuál. Esto es clave: si el servicio guardara el duplicado antes de lanzar la excepción, el test lo detectaría y fallaría.
    }

    // Metodo: eliminarProducto

    @Test
    void eliminarProducto_cuandoTieneDetalles_lanzaRecursoEnUsoYNoElimina() {

        //PREPARAR: creamos una entidad en memoria que simula un producto que ya está en la base de datosun producto que exista en la base de datos
        ProductosEntity productoExistente = new ProductosEntity();
        productoExistente.setIdProducto(5L);
        productoExistente.setNombreProducto("Arroz");
        productoExistente.setCategoria("Granos");

        // PREPARAR: el guion de los actores
        when(iProductosRepository.findById(5L)).thenReturn(Optional.of(productoExistente));                             // Cuando el Service busque el producto con ID 5, responde que sí existe (esta entidad).
        when(iDetalleFacturaRepository.contarDetallesPorProducto(5L)).thenReturn(3L);                    // Cuando el Service pregunte cuántos detalles tiene, responde 3 (tiene detalles).

        //EJECUTAR Y VERIFICAR: la exepcion
        RecursoEnUsoException exception = assertThrows(RecursoEnUsoException.class,
                () -> productoService.eliminarProducto(5L));                                                   // Ejecuta eliminarProducto(5L) y espera que lance RecursoEnUsoException.

        // VERIFICAR: el mensaje y que nunca se borro
        assertTrue(exception.getMessage().contains("Arroz"));                                                           // Comprueba que el mensaje de la excepción menciona el nombre del producto "Arroz".
        verify(iProductosRepository, never()).delete(any(ProductosEntity.class));                                       // El Service no debe borrar nada si el producto tiene detalles. any(ProductosEntity.class) = con cualquier entidad, no importa cuál.
    }

    @Test
    void eliminarProducto_cuandoNoExiste_lanzaRecursoNoEncontradoExceptionYNoElimina() {

        //PREPARAR: el repositorio dice que el producto 99 NO existe
        when(iProductosRepository.findById(99L)).thenReturn(Optional.empty());

        // EJECUTAR Y VERIFICAR la excepcion
        RecursoNoEncontradoException exception = assertThrows(RecursoNoEncontradoException.class,
                () -> productoService.eliminarProducto(99L));                                                  // Ejecuta eliminarProducto(99L) y espera que lance RecursoNoEncontradoException.

        // VERIFICAR el mensaje y que el service se detuvo en el primer paso
        assertTrue(exception.getMessage().contains("99"));                                                              // Comprueba que el mensaje de la excepción menciona el ID "99".
        verify(iDetalleFacturaRepository, never()).contarDetallesPorProducto(anyLong());                                // El Service no debe contar detalles de un producto que no existe. anyLong() = con cualquier número long, no importa cuál.
        verify(iProductosRepository, never()).delete(any(ProductosEntity.class));                                       // El Service no debe borrar nada si el producto no existe. any(ProductosEntity.class) = con cualquier entidad, no importa cuál.
    }

    @Test
    void eliminarProducto_cuandoNoTieneDetalles_eliminaElProducto() {

        // PREPARAR: un producto que existe y no tiene detalles de factura
        ProductosEntity productoExistente = new ProductosEntity();
        productoExistente.setIdProducto(5L);
        productoExistente.setNombreProducto("Arroz");
        productoExistente.setCategoria("Granos");

        // PREPARAR: el guion de los actores
        when(iProductosRepository.findById(5L)).thenReturn(Optional.of(productoExistente));                             // Cuando el Service busque el producto con ID 5, responde que sí existe (esta entidad).
        when(iDetalleFacturaRepository.contarDetallesPorProducto(5L)).thenReturn(0L);                    // Cuando el Service pregunte cuántos detalles tiene, responde 0 (no tiene).

        // EJECUTAR: el metodo es void, no hay resultado que guardar
        productoService.eliminarProducto(5L);

        // VERIFICAR: se borro exactamente ese producto
        verify(iProductosRepository).delete(productoExistente);                                                         // Verificamos que el Service SÍ llamó a delete con ese producto (el mismo que encontró).
    }

    // Metodo: actualizarProducto

    @Test
    void actualizarProducto_cuandoExiste_actualizaYRetornaElProducto() {

        // PREPARAR: datos nuevos que llegan desde el cliente
        ProductosDTO dtoEntrada = new ProductosDTO();
        dtoEntrada.setNombreProducto("Arroz Premium");
        dtoEntrada.setPrecio(new BigDecimal("5000.00"));
        dtoEntrada.setCategoria("Granos");

        ProductosEntity entidadExistente = new ProductosEntity();
        entidadExistente.setIdProducto(5L);

        ProductosEntity entidadActualizada = new ProductosEntity();
        entidadActualizada.setIdProducto(5L);

        ProductosDTO dtoRespuesta = new ProductosDTO();
        dtoRespuesta.setIdProducto(5L);
        dtoRespuesta.setNombreProducto("Arroz Premium");
        dtoRespuesta.setCategoria("Granos");

        // PREPARAR: el guion de los actores (el mapper void no lleva when)
        when(iProductosRepository.findById(5L)).thenReturn(Optional.of(entidadExistente));                              // 1. Cuando el Service busque el producto con ID 5, responde que sí existe (esta entidad)
        when(iProductosRepository.save(entidadExistente)).thenReturn(entidadActualizada);                               // 2. Cuando el Service guarde entidadExistente, responde con entidadActualizada
        when(iProductoMapper.toDTO(entidadActualizada)).thenReturn(dtoRespuesta);                                       // 3. Cuando el Service convierta entidadActualizada a DTO, responde con dtoRespuesta

        // EJECUTAR
        ProductosDTO resultado = productoService.actualizarProducto(5L, dtoEntrada);

        // VERIFICAR
        assertEquals(5L, resultado.getIdProducto());                                                            // El ID del DTO devuelto debe ser 5.
        assertEquals("Arroz Premium", resultado.getNombreProducto());                                           // El nombre debe ser "Arroz Premium".
        assertEquals("Granos", resultado.getCategoria());                                                       // La categoría debe ser "Granos".
        verify(iProductoMapper).actualizarProducto(dtoEntrada, entidadExistente);                                       // Verificamos que el Service pidió al mapper copiar el DTO sobre la entidad existente.
        verify(iProductosRepository).save(entidadExistente);                                                            // Verificamos que el Service guardó la entidad existente (no una nueva).
    }

    @Test
    void actualizarProducto_cuandoNoExiste_lanzaRecursoNoEncontradoYNoActualiza() {

        // PREPARAR: datos de entrada
        ProductosDTO dtoEntrada = new ProductosDTO();
        dtoEntrada.setNombreProducto("Arroz Premium");
        dtoEntrada.setPrecio(new BigDecimal("5000.00"));
        dtoEntrada.setCategoria("Granos");

        // PREPARAR: el repositorio dice que el producto 99 NO existe
        when(iProductosRepository.findById(99L)).thenReturn(Optional.empty());

        // EJECUTAR Y VERIFICAR la excepción
        RecursoNoEncontradoException exception = assertThrows(RecursoNoEncontradoException.class,
                () -> productoService.actualizarProducto(99L, dtoEntrada));

        // VERIFICAR el mensaje y que el service se detuvo en el primer paso
        assertTrue(exception.getMessage().contains("99"));                                                              // Comprueba que el mensaje de la excepción menciona el ID "99".
        verify(iProductoMapper, never()).actualizarProducto(any(ProductosDTO.class), any(ProductosEntity.class));       // Comprueba que el mapper nunca fue llamado: no se copiaron datos sobre ninguna entidad.
        verify(iProductosRepository, never()).save(any(ProductosEntity.class));                                         // Comprueba que el repositorio nunca guardó nada: no se actualizó ninguna entidad.
    }

    // Metodo: listarProductos

    @Test
    void listarProductos_retornaLaListaDeProductos() {

        //PREPARAR: dos entidades que simulan productos ya guardados en la base de datos.
        ProductosEntity entidad1 = new ProductosEntity();
        entidad1.setIdProducto(1L);
        entidad1.setNombreProducto("Arroz");

        ProductosEntity entidad2 = new ProductosEntity();
        entidad2.setIdProducto(2L);
        entidad2.setNombreProducto("Frijol");

        // Armamos la lista de entidades que findAll() devolvería en la vida real.
        List<ProductosEntity> listaEntidades = new ArrayList<>();
        listaEntidades.add(entidad1);
        listaEntidades.add(entidad2);

        // PREPARAR: los dos DTOs que el mapper devolvería tras convertir las entidades.
        ProductosDTO dtoEntidad1 = new ProductosDTO();
        dtoEntidad1.setIdProducto(1L);
        dtoEntidad1.setNombreProducto("Arroz");

        ProductosDTO dtoEntidad2 = new ProductosDTO();
        dtoEntidad2.setIdProducto(2L);
        dtoEntidad2.setNombreProducto("Frijol");

        List<ProductosDTO> listaDtos = new ArrayList<>();
        listaDtos.add(dtoEntidad1);
        listaDtos.add(dtoEntidad2);

        // PREPARAR: el guion de los actores
        when(iProductosRepository.findAll()).thenReturn(listaEntidades);                                                // 1. findAll() debe devolver la lista de entidades;
        when(iProductoMapper.toDTOList(listaEntidades)).thenReturn(listaDtos);                                          // 2. toDTOList() debe devolver la lista de DTOs ya "convertidos".

        // EJECUTAR: llamamos al método real del service.
        List<ProductosDTO> resultado = productoService.listarProductos();

        // VERIFCAR:
        assertEquals(2, resultado.size());                                                                      // Comprobamos que la lista tiene 2 elementos (el tamaño es correcto).
        assertEquals("Arroz", resultado.get(0).getNombreProducto());                                            // El primer elemento debe ser "Arroz".
        assertEquals("Frijol", resultado.get(1).getNombreProducto());                                           // El segundo elemento debe ser "Frijol".
        verify(iProductosRepository).findAll();                                                                         // Verificamos que el service SÍ llamó a findAll() para obtener los datos.
    }

    // Metodo: iniciarCargaCsv

    @Test
    void iniciarCargaCsv_cuandoElUsuarioNoExiste_lanzaRecursoNoEncontradoExceptionYNoCreaLaCarga() {

        // PREPARAR: archivo falso (mock) para simular el CSV que llega en la petición
        MultipartFile archivo = mock(MultipartFile.class);

        // PREPARAR: el guion, en el mismo orden en que el service llama a cada actor
        when(securityUtils.obtenerUsernameAutenticado()).thenReturn("edwinruiz1545");                             // 1. El SecurityUtils dice que el usuario autenticado es "edwinruiz1545"
        when(iUsuarioRepository.findByUsername("edwinruiz1545")).thenReturn(Optional.empty());                    // 2. El repositorio dice que ese usuario NO existe

        // EJECUTAR Y VERIFICAR la excepción
        RecursoNoEncontradoException exception = assertThrows(RecursoNoEncontradoException.class,
                () -> productoService.iniciarCargaCsv(archivo));

        // VERIFICAR el mensaje y que el service se detuvo en el primer paso
        assertTrue(exception.getMessage().contains("edwinruiz1545"));                                                   // Comprueba que el mensaje de la excepción menciona el username "edwinruiz1545".
        verify(iCargaCsvService, never()).crearCargaPendiente(any(String.class), any(UsuarioEntity.class));             // Comprueba que crearCargaPendiente nunca se ejecutó (con cualquier String y cualquier UsuarioEntity).
        verify(csvProcesadorService, never()).guardarCsv(any(byte[].class), anyLong());                                 // Comprueba que guardarCsv nunca se ejecutó (con cualquier arreglo de bytes y cualquier long).
    }

    @Test
    void iniciarCargaCsv_cuandoNoSePuedeLeerElArchivo_lanzaSolicitudInvalidaYNoCreaLaCarga() throws IOException {       // throws IOException: el mock de getBytes() puede lanzar IOException (excepción checked) y el compilador exige manejarla o declararla.

        // PREPARAR: datos. El usuario SÍ existe
        UsuarioEntity usuarioEnt = new UsuarioEntity();
        usuarioEnt.setUsername("edwinruiz1545");

        // PREPARAR: archivo falso (mock) para simular el CSV que llega en la petición
        MultipartFile archivo = mock(MultipartFile.class);

        // PREPARAR: el guion, en el mismo orden en que el service llama a cada actor
        when(securityUtils.obtenerUsernameAutenticado()).thenReturn("edwinruiz1545");                             // 1. El SecurityUtils dice que el usuario autenticado es "edwinruiz1545"
        when(iUsuarioRepository.findByUsername("edwinruiz1545")).thenReturn(Optional.of(usuarioEnt));                   // 2. El repositorio dice que ese usuario SÍ existe
        when(archivo.getBytes()).thenThrow(new IOException("Error de lectura"));                                        // 3. Pero leer los bytes del archivo falla (lanza IOException)

        // EJECUTAR Y VERIFICAR la excepción
        SolicitudInvalidaException exception = assertThrows(SolicitudInvalidaException.class,
                () -> productoService.iniciarCargaCsv(archivo));

        // VERIFICAR el mensaje y que el service se detuvo al leer el archivo
        assertTrue(exception.getMessage().contains("No se pudo leer el archivo"));                                      // Comprueba que el mensaje de la excepción menciona: "No se pudo leer el archivo"
        verify(iCargaCsvService, never()).crearCargaPendiente(any(String.class), any(UsuarioEntity.class));             // Comprueba que crearCargaPendiente nunca se ejecutó (con cualquier String y cualquier UsuarioEntity).
        verify(csvProcesadorService, never()).guardarCsv(any(byte[].class), anyLong());                                 // Comprueba que guardarCsv nunca se ejecutó (con cualquier arreglo de bytes y cualquier long).
    }

    @Test
    void iniciarCargaCsv_cuandoTodoSaleBien_creaLaCargaDisparaElProcesoYRetornaElId() throws IOException {

        // PREPARAR: datos. El usuario SÍ existe y el archivo trae contenido
        UsuarioEntity usuarioEnt = new UsuarioEntity();
        usuarioEnt.setUsername("edwinruiz1545");

        // Simula el contenido del CSV como bytes (el Service espera byte[] porque MultipartFile.getBytes() devuelve byte[]).
        byte[] contenidoArchivo = "Arroz,4500.00,Granos".getBytes();

        // PREPARAR: archivo falso (mock) para simular el CSV que llega en la petición
        MultipartFile archivo = mock(MultipartFile.class);

        // PREPARAR: el guion, en el mismo orden en que el service llama a cada actor
        when(securityUtils.obtenerUsernameAutenticado()).thenReturn("edwinruiz1545");                             // 1. El usuario autenticado es "edwinruiz1545"
        when(iUsuarioRepository.findByUsername("edwinruiz1545")).thenReturn(Optional.of(usuarioEnt));                   // 2. Ese usuario SÍ existe
        when(archivo.getBytes()).thenReturn(contenidoArchivo);                                                          // 3. Leer los bytes del archivo funciona
        when(archivo.getOriginalFilename()).thenReturn("productos.csv");                                          // 4. El archivo se llama "productos.csv"
        when(iCargaCsvService.crearCargaPendiente("productos.csv", usuarioEnt)).thenReturn(4L);       // 5. Se crea la carga PENDIENTE y su ID es 4

        // EJECUTAR
        Long resultado = productoService.iniciarCargaCsv(archivo);

        // VERIFICAR: devuelve el id de la carga y dispara el proceso con los datos correctos
        assertEquals(4L, resultado);                                                                            // El ID devuelto debe ser 4
        verify(iCargaCsvService).crearCargaPendiente("productos.csv", usuarioEnt);                          // Se creó la carga con el nombre y el usuario correctos
        verify(csvProcesadorService).guardarCsv(contenidoArchivo, 4L);                                           // Se disparó el procesamiento con los bytes y el ID
    }
}