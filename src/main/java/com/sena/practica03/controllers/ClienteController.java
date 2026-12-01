package com.sena.practica03.controllers;

import java.util.List;

// Importaciones de Spring Framework para manejo de solicitudes HTTP y anotaciones
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Importaciones de clases y anotaciones necesarias para el controlador
import com.sena.practica03.dtos.ClienteDto;
import com.sena.practica03.dtos.ClienteDtoResponse;
import com.sena.practica03.exceptions.ApiErrorResponse;
import com.sena.practica03.services.ClienteServices;

// Documentación Swagger - OpenAPI
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
// Validación de datos de entrada
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/clientes")
@RequiredArgsConstructor

// Agrupa las operaciones del controlador en Swagger para la gestión de clientes
// del sistema veterinario
// las agrupa bajo el nombre "Clientes" y proporciona una descripción general de
// las operaciones disponibles.
@Tag(name = "Clientes", description = "Operaciones para la gestión de clientes "
        + "del sistema veterinario")
public class ClienteController {

    private final ClienteServices cliser;

    // ==================================================
    // 1. REGISTRAR CLIENTE
    // ==================================================
    // uso de @Valid para validar los datos de entrada del cliente en el cuerpo de
    // la solicitud HTTP. Si los datos no cumplen con las restricciones definidas en
    // la clase ClienteDto, se generará una excepción de validación y se devolverá
    // un error al cliente.
    @Operation(summary = "Registrar un nuevo cliente", description = """
            Permite registrar un cliente en el sistema veterinario.

            Valida la existencia del tipo de cliente, tipo de
            documento y ciudad.

            Verifica que el número de documento y el nombre
            de usuario no se encuentren registrados.

            Crea la cuenta de autenticación y asigna
            automáticamente el rol ROLE_CLIENTE.

            En caso de encontrar múltiples errores de validación,
            estos se retornan en una única respuesta.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "201", description = "Cliente registrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteDtoResponse.class))),

            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),

            @ApiResponse(responseCode = "422", description = "Errores encontrados durante la validación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/crear")
    public ResponseEntity<ClienteDtoResponse> saveCli(
            @Valid @RequestBody ClienteDto dto) {

        ClienteDtoResponse clisave = cliser.guardar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clisave);
    }

    // ==================================================
    // 2. CONSULTAR TODOS LOS CLIENTES
    // ==================================================

    @Operation(summary = "Listar todos los clientes", description = """
            Retorna una colección con todos los clientes
            registrados en el sistema veterinario.

            Si no existen clientes registrados, retorna
            una colección vacía.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ClienteDtoResponse.class)))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<List<ClienteDtoResponse>> todosCli() {

        return ResponseEntity.ok(cliser.listarTodos());
    }

    // ==================================================
    // 3. CONSULTAR CLIENTE POR ID MEDIANTE URL
    // ==================================================

    @Operation(summary = "Consultar cliente por ID", description = """
            Permite consultar la información de un cliente
            mediante su identificador único.

            El identificador se recibe como parámetro
            de ruta en la URL.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Cliente encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteDtoResponse.class))),

            @ApiResponse(responseCode = "400", description = "Formato del identificador inválido"),

            @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDtoResponse> cliporId(

            @Parameter(description = "Identificador único del cliente", example = "1", required = true) @PathVariable Long id) {

        return ResponseEntity.ok(cliser.buscaCliId(id));
    }

    // ==================================================
    // 4. CONSULTAR CLIENTE POR ID MEDIANTE REQUEST BODY
    // ==================================================

    @Operation(summary = "Consultar cliente mediante el cuerpo de la solicitud", description = """
            Permite consultar un cliente enviando su
            identificador dentro de un objeto JSON.

            A diferencia de la consulta mediante GET,
            el identificador se recibe en el cuerpo
            de la solicitud HTTP.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Cliente encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteDtoResponse.class))),

            @ApiResponse(responseCode = "400", description = "Solicitud o identificador inválido"),

            @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/buscar")
    public ResponseEntity<ClienteDtoResponse> cliporId2(
            @RequestBody ClienteDto dto) {

        return ResponseEntity.ok(
                cliser.buscaCliId(dto.getId()));
    }

    // ==================================================
    // 5. CONSULTAR CLIENTE POR DOCUMENTO
    // ==================================================

    @Operation(summary = "Consultar cliente por documento", description = """
            Permite consultar un cliente mediante el tipo
            y número de documento de identificación.

            Ambos valores se reciben como parámetros
            de consulta en la URL.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Cliente encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteDtoResponse.class))),

            @ApiResponse(responseCode = "400", description = "Parámetros de consulta inválidos"),

            @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/buscar/documento")
    public ResponseEntity<ClienteDtoResponse> cliporDoc(

            @Parameter(description = "Identificador del tipo de documento", example = "1", required = true) @RequestParam Byte tipoDocId,

            @Parameter(description = "Número de documento del cliente", example = "1234567890", required = true) @RequestParam String numDoc) {

        return ResponseEntity.ok(
                cliser.buscarPorDocumento(tipoDocId, numDoc));
    }

    // ==================================================
    // 6. ACTUALIZAR CLIENTE
    // ==================================================

    @Operation(summary = "Actualizar información de un cliente", description = """
            Permite actualizar la información de un cliente
            previamente registrado.

            El identificador se recibe mediante la URL
            y los datos mediante el cuerpo de la solicitud.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Cliente actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteDtoResponse.class))),

            @ApiResponse(responseCode = "400", description = "Solicitud o identificador inválido"),

            @ApiResponse(responseCode = "404", description = "Cliente o recurso relacionado no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ClienteDtoResponse> upateCli(

            @Parameter(description = "Identificador del cliente a actualizar", example = "1", required = true) @Valid @PathVariable Long id,

            @RequestBody ClienteDto dto) {

        ClienteDtoResponse clienteActualizado = cliser.actualizar(id, dto);

        return ResponseEntity.ok(clienteActualizado);
    }

    // ==================================================
    // 7. ELIMINAR CLIENTE
    // ==================================================

    @Operation(summary = "Eliminar un cliente", description = """
            Permite eliminar físicamente un cliente
            mediante su identificador único.

            Si la operación se realiza correctamente,
            no retorna contenido en el cuerpo de la respuesta.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "204", description = "Cliente eliminado correctamente", content = @Content),

            @ApiResponse(responseCode = "400", description = "Formato del identificador inválido"),

            @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(

            @Parameter(description = "Identificador del cliente a eliminar", example = "1", required = true) @PathVariable long id) {

        cliser.eliminar(id);

        return ResponseEntity.noContent().build();
    }

}