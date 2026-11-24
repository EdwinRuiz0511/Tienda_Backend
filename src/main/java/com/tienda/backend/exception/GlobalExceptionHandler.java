package com.tienda.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class  GlobalExceptionHandler {

    //Exepciones Personalizadas

    /**
     * Se lanza cuando el service busca algo por ID (findById) y no lo encuentra → 404
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<?> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        log.warn("Recurso no encontrado: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Se lanza cuando el service detecta manualmente que algo ya existe (ej. producto por nombre) → 409
     */
    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<?> manejarDuplicado(RecursoDuplicadoException ex) {
        log.warn("Recurso duplicado: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Se lanza cuando el service detecta una regla de negocio inválida que no es un simple @NotNull
     * (ej. "todos los detalles deben pertenecer a la misma factura") → 400
     */
    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<?> manejarSolicitudInvalida(SolicitudInvalidaException ex) {
        log.warn("Solicitud invalida: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Se lanza cuando el service detecta que un recurso no se puede eliminar porque otros registros dependen de él
     * (ej. un producto que ya aparece en detalles de factura) → 409
     */
    @ExceptionHandler(RecursoEnUsoException.class)
    public ResponseEntity<?> manejarRecursoEnUso(RecursoEnUsoException ex) {
        log.warn("Recurso en uso: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    // ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Exepciones de Validaciones

    /**
     * Salta cuando falla una anotación de Bean Validation (@NotNull, @Positive, etc.) sobre
     * un DTO individual recibido con @RequestBody (ej. POST /detalle-factura/crear) → 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> manejarValidacion(MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));

        log.warn("Validación fallida: {}", errores);

        Map<String, Object> body = new LinkedHashMap<>();                                                               // Usamos LinkedHashMap, para garantizar el orden en la respuesta JSON
        body.put("fecha", LocalDateTime.now());
        body.put("codigo", HttpStatus.BAD_REQUEST.value());
        body.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        body.put("mensaje", "Datos de entrada inválidos");
        body.put("errores", errores);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Salta cuando falla una anotación de Bean Validation DENTRO de elementos de un List<DTO>
     * recibido con @RequestBody (ej. POST /detalle-factura/crear-lista) → 400
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<?> manejarValidacionParametros(HandlerMethodValidationException ex) {

        Map<String, String> errores = new LinkedHashMap<>();

        for (ParameterValidationResult resultado : ex.getParameterValidationResults()) {
            for (MessageSourceResolvable error : resultado.getResolvableErrors()) {

                String campo;
                if (error instanceof FieldError) {
                    FieldError fieldError = (FieldError) error;
                    campo = fieldError.getField();
                } else {
                    campo = resultado.getMethodParameter().getParameterName();
                }
                errores.putIfAbsent(campo, error.getDefaultMessage());
            }
        }

        log.warn("Validación fallida: {}", errores);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("fecha", LocalDateTime.now());
        body.put("codigo", HttpStatus.BAD_REQUEST.value());
        body.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        body.put("mensaje", "Datos de entrada inválidos");
        body.put("errores", errores);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Salta cuando Jackson no puede ni siquiera construir el objeto desde el JSON
     * (ej. mandar texto donde se espera un número) → 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> manejarFormatoInvalido(HttpMessageNotReadableException ex) {
        log.warn("No se pudo leer el cuerpo de la solicitud: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El formato de los datos enviados no es valido");
    }

    // ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Exepciones de Base de Datos

    /**
     * Red de seguridad a nivel de base de datos: salta si algo viola una restricción SQL
     * (unique=true, nullable=false) que no fue atrapada antes por el DTO → 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> manejarViolacionIntegridad(DataIntegrityViolationException ex) {
        log.warn("Violacion de restricción de integridad: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.CONFLICT, "El recurso ya existe o viola una restricción de la base de datos");
    }

    // ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Exepciones de Seguridad

    /**
     * Credenciales inválidas en el login (usuario inexistente o contraseña incorrecta) → 401
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> manejarCredencialesInvalidasEnLogin(BadCredentialsException ex) {
        log.warn("Intento de login con credenciales Invalidas");
        return construirRespuesta(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
    }

    /**
     * Se lanza cuando un usuario YA logueado intenta hacer una acción para la que no tiene
     * el rol o permiso necesario (ej. un USER intentando listar las facturas de otro usuario) → 403
     */
    @ExceptionHandler(AccessDeniedException.class)
     public ResponseEntity<?> manejarAccesoDenegado(AccessDeniedException ex) {
        log.warn("Intento de acceso no autorizado: {}", ex.getMessage());
        return construirRespuesta(HttpStatus.FORBIDDEN, ex.getMessage());
     }

    // ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Excepciones de Rutas y Metodos HTTP

    /**
     * Se lanza cuando se usa un método HTTP que la ruta no tiene
     * (ej. un GET a una ruta que solo acepta DELETE) → 405
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> manejarMetodoNoPermitido(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("Metodo HTTP no permitido: {} {}", request.getMethod(), request.getRequestURI());
        return construirRespuesta(HttpStatus.METHOD_NOT_ALLOWED, "El metodo HTTP utilizado no esta permitido para esta ruta");
    }

    /**
     * Se lanza cuando la ruta solicitada no existe (ej. /producto/rutaquenoexiste) → 404
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<?> manejarRutaNoEncontrada(NoResourceFoundException ex, HttpServletRequest request) {
        log.warn("Ruta no encontrada: {} {}", request.getMethod(), request.getRequestURI());
        return construirRespuesta(HttpStatus.NOT_FOUND, "La ruta solicitada no existe");
    }
    /**
     * Se lanza cuando un valor de la URL no se puede convertir al tipo que espera el método
     * (ej. /producto/eliminarProducto/abc, donde se espera un número) → 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> manejarTipoArgumentoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Parametro con formato invalido: {} en --> {} {}", ex.getName(), request.getMethod(), request.getRequestURI());
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El valor enviado para el parametro --> °" + ex.getName() + "° no tiene el formato correcto");
    }

    // ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Excepciones de Archivos
    /**
     * Se lanza cuando el archivo subido supera el peso máximo permitido (ej. un CSV de más de 1 MB) → 413
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> manejarArchivoDemasiadoGrande(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Archivo demasiado grande en --> {} {}", request.getMethod(), request.getRequestURI());
        return construirRespuesta(HttpStatus.CONTENT_TOO_LARGE, "El archivo enviado supera el peso maximo permitido");
    }

    /**
     * Se lanza cuando la petición no es de tipo multipart
     * (ej. subir un archivo sin enviarlo como form-data) → 400
     */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<?> manejarPeticionNoMultipart(MultipartException ex, HttpServletRequest request) {
        log.warn("Peticion sin formato multipart en --> {} {}", request.getMethod(), request.getRequestURI());
        return construirRespuesta(HttpStatus.BAD_REQUEST, "La peticion debe enviarse como form-data con el archivo adjunto");
    }

    /**
     * Se lanza cuando la petición es multipart pero falta una parte obligatoria
     * (ej. no viene el campo archivoCsv) → 400
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<?> manejarParteArchivoAusente(MissingServletRequestPartException ex, HttpServletRequest request) {
        log.warn("Clave del archivo incorrecta o ausente, se esperaba: °{}° en --> {} {}", ex.getRequestPartName(), request.getMethod(), request.getRequestURI());
        return construirRespuesta(HttpStatus.BAD_REQUEST, "La clave del archivo es incorrecta o falta. Debe enviarse con la clave --> °" + ex.getRequestPartName() + "°");
    }

    // ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    /**
     * Red de seguridad final: cualquier excepción no prevista por los handlers de arriba → 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> manejarErrorInesperado(Exception ex) {
        log.error("Error inesperado al procesar la solicitud: ", ex);
        return construirRespuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }


    /**
     * Método auxiliar privado: arma el JSON de respuesta estándar (fecha, código, error, mensaje)
     * para todos los handlers que no necesitan el mapa extra de "errores" por campo
     */
    private ResponseEntity<?> construirRespuesta(HttpStatus status, String mensaje) {

        Map<String, Object> body = new LinkedHashMap<>();                                                               // Usamos LinkedHashMap, para garantizar el orden en la respuesta JSON
        body.put("fecha", LocalDateTime.now());
        body.put("codigo", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("mensaje", mensaje);

        return ResponseEntity.status(status).body(body);
    }
}
