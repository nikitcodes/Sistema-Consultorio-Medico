
-- #####################################################################
-- ##  01_tablas.sql
-- #####################################################################
-- =====================================================================
--  01_tablas.sql  —  Base de datos vizzval desde CERO
--  ¡OJO! Borra la base de datos vizzval si ya existe.
--  Autenticación sin hash: persona.contrasena (texto, inicial = DNI)
-- =====================================================================
DROP DATABASE IF EXISTS vizzval;
CREATE DATABASE vizzval CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vizzval;

CREATE TABLE laboratorio_externo(
    id              INT             AUTO_INCREMENT,
    ruc             VARCHAR(11)     NOT NULL        COMMENT 'RUC del laboratorio (11 dígitos)',
    razon_social    VARCHAR(200)    NOT NULL,
    direccion       VARCHAR(300),
    telefono        VARCHAR(20),
    es_proveedor_exclusivo BOOLEAN  NOT NULL DEFAULT TRUE,
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_lab_ruc (ruc),
    CONSTRAINT chk_lab_ruc_formato CHECK (ruc REGEXP '^[0-9]{11}$')
);
 
CREATE TABLE persona (
    id              INT             AUTO_INCREMENT  COMMENT 'PK autogenerada, compartida por toda la jerarquía CTI',
    tipo_persona    ENUM(
                        'PACIENTE',
                        'MEDICO_GENERAL',
                        'MEDICO_ESPECIALISTA',
                        'PERSONAL_ADMINISTRATIVO',
                        'PERSONAL_ENFERMERIA'
                    ) NOT NULL                      COMMENT 'Discriminador CTI: indica el subtipo concreto',
    dni             CHAR(8)         NOT NULL        COMMENT 'Documento Nacional de Identidad (8 dígitos)',
    nombres         VARCHAR(100)    NOT NULL,
    apellidos       VARCHAR(100)    NOT NULL,
    telefono        VARCHAR(20)     DEFAULT '',
    correo          VARCHAR(150)    DEFAULT '',
    contrasena      VARCHAR(100)    NULL            COMMENT 'Contraseña de acceso. Al crear la cuenta = DNI',
    fecha_nacimiento DATE           NOT NULL,
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_persona_dni (dni),
    INDEX   idx_persona_tipo (tipo_persona)
);
 
CREATE TABLE paciente (
    id                          INT         NOT NULL COMMENT 'PK + FK → persona.id (CTI 1:1)',
    contacto_emergencia         VARCHAR(100) DEFAULT 'No registrado',
 
    PRIMARY KEY (id),
    CONSTRAINT fk_paciente_persona
        FOREIGN KEY (id) REFERENCES persona(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
 
CREATE TABLE empleado (
    id                  INT             NOT NULL COMMENT 'PK + FK → persona.id (CTI 1:1)',
    codigo_empleado     VARCHAR(50)     NOT NULL,
    sueldo_base         DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    fecha_ingreso       DATE            NOT NULL,
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_empleado_codigo (codigo_empleado),
    CONSTRAINT fk_empleado_persona
        FOREIGN KEY (id) REFERENCES persona(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_empleado_sueldo CHECK (sueldo_base >= 0.00)
);
 
CREATE TABLE medico (
    id              INT             NOT NULL COMMENT 'PK + FK → empleado.id (CTI 1:1)',
    cmp             VARCHAR(20)     NOT NULL COMMENT 'Número del Colegio Médico del Perú',
    especialidad    ENUM(
                        'MEDICINA_GENERAL',
                        'CIRUGIA_CARDIOVASCULAR',
                        'GINECOLOGIA',
                        'TRAUMATOLOGIA',
                        'OFTALMOLOGIA',
                        'NUTRICION',
                        'UROLOGIA',
                        'MEDICINA_INTERNA'
                    ) NOT NULL       COMMENT 'Especialidad médica asignada',
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_medico_cmp (cmp),
    CONSTRAINT fk_medico_empleado
        FOREIGN KEY (id) REFERENCES empleado(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
 
CREATE TABLE medico_general (
    id                      INT             NOT NULL COMMENT 'PK + FK → medico.id (CTI 1:1)',
    bono_por_ecografia      DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    cantidad_ecografias_mes INT             NOT NULL DEFAULT 0,
 
    PRIMARY KEY (id),
    CONSTRAINT fk_medgen_medico
        FOREIGN KEY (id) REFERENCES medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_medgen_bono CHECK (bono_por_ecografia >= 0.00),
    CONSTRAINT chk_medgen_cant CHECK (cantidad_ecografias_mes >= 0)
);
 
CREATE TABLE medico_especialista (
    id                          INT             NOT NULL COMMENT 'PK + FK → medico.id (CTI 1:1)',
    es_freelance                BOOLEAN         NOT NULL DEFAULT FALSE,
    porcentaje_honorario        DECIMAL(5,4)    NOT NULL DEFAULT 0.0000 COMMENT 'Valor entre 0.0000 y 1.0000',
    honorarios_acumulados_mes   DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
 
    PRIMARY KEY (id),
    CONSTRAINT fk_medesp_medico
        FOREIGN KEY (id) REFERENCES medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_medesp_porcent CHECK (porcentaje_honorario BETWEEN 0.0000 AND 1.0000),
    CONSTRAINT chk_medesp_honor  CHECK (honorarios_acumulados_mes >= 0.00)
);
 
CREATE TABLE personal_administrativo (
    id                      INT             NOT NULL COMMENT 'PK + FK → empleado.id (CTI 1:1)',
    cargo                   ENUM(
                                'GERENTE_GENERAL',
                                'DIRECTOR_MEDICO',
                                'ADMINISTRADOR',
                                'SECRETARIA',
                                'ENFERMERA_JEFE'
                            ) NOT NULL       COMMENT 'Cargo administrativo según la estructura orgánica',
    bonificacion_gestion    DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
 
    PRIMARY KEY (id),
    CONSTRAINT fk_padmin_empleado
        FOREIGN KEY (id) REFERENCES empleado(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_padmin_bonif CHECK (bonificacion_gestion >= 0.00)
);
 
CREATE TABLE personal_enfermeria (
    id                  INT             NOT NULL COMMENT 'PK + FK → empleado.id (CTI 1:1)',
    colegiatura_cep     VARCHAR(30)     NOT NULL COMMENT 'Colegio de Enfermeros del Perú',
    turno_asignado      VARCHAR(30)     NOT NULL DEFAULT 'Mañana',
 
    PRIMARY KEY (id),
    CONSTRAINT fk_penfer_empleado
        FOREIGN KEY (id) REFERENCES empleado(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
 
CREATE TABLE servicio_medico (
    id              INT             AUTO_INCREMENT  COMMENT 'PK autogenerada para toda la jerarquía CTI',
    tipo_servicio   ENUM(
                        'CONSULTA_MEDICA',
                        'PROCEDIMIENTO_CARDIOVASCULAR',
                        'EXAMEN_LABORATORIO',
                        'ECOGRAFIA'
                    ) NOT NULL                      COMMENT 'Discriminador CTI: indica el subtipo de servicio',
    codigo          VARCHAR(50)     NOT NULL        COMMENT 'Código interno del servicio (ej: CNS-GIN)',
    nombre          VARCHAR(200)    NOT NULL,
    precio_base     DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_servmed_codigo (codigo),
    INDEX   idx_servmed_tipo (tipo_servicio),
    CONSTRAINT chk_servmed_precio CHECK (precio_base >= 0.00)
);
 
CREATE TABLE consulta_medica (
    id                              INT             NOT NULL COMMENT 'PK + FK → servicio_medico.id (CTI 1:1)',
    especialidad                    ENUM(
                                        'MEDICINA_GENERAL',
                                        'CIRUGIA_CARDIOVASCULAR',
                                        'GINECOLOGIA',
                                        'TRAUMATOLOGIA',
                                        'OFTALMOLOGIA',
                                        'NUTRICION',
                                        'UROLOGIA',
                                        'MEDICINA_INTERNA'
                                    ) NOT NULL  COMMENT 'Forma de clasificar una consulta para la analítica de ganancia',
    medico_asignado_id              INT             NOT NULL COMMENT 'FK → medico.id',
    porcentaje_retencion_centro     DECIMAL(5,4)    NOT NULL COMMENT 'Porcentaje retenido por Vizvall (0.10 a 1.00)',
 
    PRIMARY KEY (id),
    INDEX   idx_cm_medico (medico_asignado_id),
    CONSTRAINT fk_cm_servmed
        FOREIGN KEY (id) REFERENCES servicio_medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_cm_medico
        FOREIGN KEY (medico_asignado_id) REFERENCES medico(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_cm_retencion CHECK (porcentaje_retencion_centro BETWEEN 0.1000 AND 1.0000)
);
 
CREATE TABLE examen_laboratorio (
    id                                  INT             NOT NULL COMMENT 'PK + FK → servicio_medico.id (CTI 1:1)',
    indicaciones_preparacion            VARCHAR(255)    DEFAULT 'Sin indicaciones especiales',
    laboratorio_convenio_id             INT             NOT NULL COMMENT 'FK → laboratorio_externo.id',
 
    PRIMARY KEY (id),
    INDEX   idx_el_laboratorio (laboratorio_convenio_id),
    CONSTRAINT fk_el_servmed
        FOREIGN KEY (id) REFERENCES servicio_medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_el_laboratorio
        FOREIGN KEY (laboratorio_convenio_id) REFERENCES laboratorio_externo(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
    
);
 
CREATE TABLE procedimiento_cardiovascular (
    id                          INT             NOT NULL COMMENT 'PK + FK → servicio_medico.id (CTI 1:1)',
    tipo_curacion               VARCHAR(200),
    costo_insumos_especiales    DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    honorario_cirujano          DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    cirujano_responsable_id     INT             NOT NULL COMMENT 'FK → medico_especialista.id',
 
    PRIMARY KEY (id),
    INDEX   idx_pc_cirujano (cirujano_responsable_id),
    CONSTRAINT fk_pc_servmed
        FOREIGN KEY (id) REFERENCES servicio_medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pc_cirujano
        FOREIGN KEY (cirujano_responsable_id) REFERENCES medico_especialista(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_pc_insumos   CHECK (costo_insumos_especiales >= 0.00),
    CONSTRAINT chk_pc_honorario CHECK (honorario_cirujano >= 0.00)
);
 
CREATE TABLE procedimiento_ecografia (
    id                      INT             NOT NULL COMMENT 'PK + FK → servicio_medico.id (CTI 1:1)',
    region_anatomica        VARCHAR(100)    COMMENT 'Ej: Abdominal, Pélvica, Tiroidea, Obstétrica',
    costo_insumos_ecografo  DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    bonificacion_medico     DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    medico_operador_id      INT             NOT NULL COMMENT 'FK → medico_general.id',
 
    PRIMARY KEY (id),
    INDEX   idx_pe_operador (medico_operador_id),
    CONSTRAINT fk_pe_servmed
        FOREIGN KEY (id) REFERENCES servicio_medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pe_operador
        FOREIGN KEY (medico_operador_id) REFERENCES medico_general(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_pe_insumos CHECK (costo_insumos_ecografo >= 0.00),
    CONSTRAINT chk_pe_bonif  CHECK (bonificacion_medico >= 0.00)
);
 
CREATE TABLE horario_disponibilidad (
    id              INT             AUTO_INCREMENT,
    medico_id       INT             NOT NULL        COMMENT 'FK → medico.id',
    fecha           DATE            NOT NULL,
    hora_inicio     TIME            NOT NULL,
    hora_fin        TIME            NOT NULL,
    esta_reservado  BOOLEAN         NOT NULL DEFAULT FALSE,
 
    PRIMARY KEY (id),
    INDEX   idx_hd_medico (medico_id),
    INDEX   idx_hd_fecha  (fecha),
    CONSTRAINT fk_hd_medico
        FOREIGN KEY (medico_id) REFERENCES medico(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_hd_horario CHECK (hora_fin > hora_inicio)
);
 
CREATE TABLE triaje (
    id                          INT             AUTO_INCREMENT,
    peso_kg                     DECIMAL(5,2)    NOT NULL,
    talla_metros                DECIMAL(4,2)    NOT NULL,
    presion_arterial            VARCHAR(20)     NULL            COMMENT 'Formato sistólica/diastólica (ej: 120/80)',
    temperatura_celsius         DECIMAL(4,1)    NOT NULL,
    frecuencia_cardiaca_lpm     INT             NOT NULL,
    fecha_hora                  DATETIME        NOT NULL        DEFAULT CURRENT_TIMESTAMP,
    enfermero_id                INT             NOT NULL        COMMENT 'FK → personal_enfermeria.id',
    paciente_id                 INT             NULL            COMMENT 'FK → paciente.id (paciente al que se le tomó el triaje)',
    
    PRIMARY KEY (id),
    INDEX   idx_triaje_enfermero (enfermero_id),
    INDEX   idx_triaje_fecha     (fecha_hora),
    INDEX   idx_triaje_paciente  (paciente_id),
    
    CONSTRAINT chk_triaje_peso  CHECK (peso_kg > 0),
    CONSTRAINT chk_triaje_talla CHECK (talla_metros > 0),
    CONSTRAINT chk_triaje_temp  CHECK (temperatura_celsius BETWEEN 30.0 AND 45.0),
    CONSTRAINT chk_triaje_fc    CHECK (frecuencia_cardiaca_lpm BETWEEN 20 AND 300),
    
    CONSTRAINT fk_triaje_enfermero
        FOREIGN KEY (enfermero_id) REFERENCES personal_enfermeria(id)
        ON DELETE CASCADE ON UPDATE CASCADE,

    CONSTRAINT fk_triaje_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);
 
CREATE TABLE pago (
    id                      INT             AUTO_INCREMENT,
    codigo_transaccion      VARCHAR(50)     NOT NULL,
    monto_total             DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    monto_reserva          DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    monto_descuento         DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    metodo_pago             ENUM(
                                'YAPE','PLIN','EFECTIVO','TARJETA','TRANSFERENCIA'
                            )  NOT NULL             COMMENT 'Método de pago utilizado',
    estado_pago             ENUM(
                                'PENDIENTE',
                                'EN_VERIFICACION',
                                'ADELANTO_PAGADO',
                                'PAGADO_TOTAL',
                                'POR_REEMBOLSAR',
                                'REEMBOLSADO',
                                'RECHAZADO'
                            ) NOT NULL DEFAULT 'PENDIENTE' COMMENT 'Estado del flujo de validación y pago',
    referencia_operacion    VARCHAR(100)    NULL            COMMENT 'Código de operación Yape/Plin/Transferencia bancaria',
    comprobante_hash        VARCHAR(64)     NULL            COMMENT 'Hash SHA-256 de la imagen/voucher (anti-duplicidad)',
    comprobante_url         VARCHAR(500)    NULL            COMMENT 'Ruta/URL de la imagen de la evidencia de pago',
    razon_caso              ENUM(
                                'NINGUNO',
                                'PAGO_NO_CONFIRMADO',
                                'DEVOLUCION_PENDIENTE',
                                'RECLAMO_PACIENTE',
                                'RESERVA_VENCIDA_CON_PAGO',
                                'OPERACION_DUPLICADA'
                            ) NOT NULL DEFAULT 'NINGUNO'    COMMENT 'Enum de razones de caso para mitigar fallos y confirmar',
    fecha_pago              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_limite_verificacion DATETIME      NULL            COMMENT 'Plazo máximo de verificación antes de vencer la reserva',
    admin_revisor_id        INT             NULL            COMMENT 'FK → personal_administrativo.id (auditoría de quién validó/rechazó)',
    fecha_revision          DATETIME        NULL            COMMENT 'Fecha y hora en que el admin validó o rechazó',
    nota_revision           VARCHAR(255)    NULL            COMMENT 'Nota del admin o motivo obligatorio al rechazar',
    monto_reembolsado       DECIMAL(10,2)   NOT NULL DEFAULT 0.00 COMMENT 'Monto devuelto al paciente en POR_REEMBOLSAR',
    fecha_reembolso         DATETIME        NULL            COMMENT 'Fecha efectiva en que se realizó el reembolso',

    PRIMARY KEY (id),
    UNIQUE  KEY uq_pago_cod_tx (codigo_transaccion),
    UNIQUE  KEY uq_pago_metodo_operacion (metodo_pago, referencia_operacion),
    UNIQUE  KEY uq_pago_comprobante_hash (comprobante_hash),
    INDEX   idx_pago_estado (estado_pago),
    INDEX   idx_pago_razon_caso (razon_caso),
    INDEX   idx_pago_admin (admin_revisor_id),
    CONSTRAINT fk_pago_admin
        FOREIGN KEY (admin_revisor_id) REFERENCES personal_administrativo(id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_pago_total    CHECK (monto_total >= 0.00),
    CONSTRAINT chk_pago_adelanto CHECK (monto_reserva >= 0.00),
    CONSTRAINT chk_pago_desc     CHECK (monto_descuento >= 0.00),
    CONSTRAINT chk_pago_reembolso CHECK (monto_reembolsado >= 0.00)
);

CREATE TABLE info_pago_clinica (
    id                      INT             AUTO_INCREMENT,
    metodo_pago             ENUM('YAPE','PLIN','TRANSFERENCIA','TARJETA') NOT NULL,
    titular                 VARCHAR(200)    NOT NULL DEFAULT 'Centro Médico Vizvall S.A.C.',
    numero_o_cuenta         VARCHAR(100)    NOT NULL COMMENT 'Número telefónico para Yape/Plin o cuenta corriente/CCI',
    banco                   VARCHAR(100)    NULL,
    instrucciones           TEXT            NOT NULL,
    politica_devolucion     TEXT            NOT NULL,
    activo                  BOOLEAN         NOT NULL DEFAULT TRUE,

    PRIMARY KEY (id),
    UNIQUE  KEY uq_info_pago_metodo (metodo_pago)
);
 
CREATE TABLE cita_medica (
    id                          INT             AUTO_INCREMENT,
    codigo_cita                 VARCHAR(50)     NOT NULL        COMMENT 'Código de la cita (ej: C-1001)',
    paciente_id                 INT             NOT NULL        COMMENT 'FK → paciente.id',
    medico_id                   INT             NOT NULL        COMMENT 'FK → medico.id',
    servicio_medico_id          INT             NULL        COMMENT 'FK → servicio_medico.id',
    fecha_cita                  DATE            NOT NULL,
    hora_cita                   TIME            NOT NULL,
    estado_cita                 ENUM(
                                    'PENDIENTE','CONFIRMADA','TRIAJE_REALIZADO','ATENDIDA','CANCELADA','REPROGRAMADA'
                                ) NOT NULL DEFAULT 'PENDIENTE',
    pago_id                     INT             		        COMMENT 'FK → pago.id (pago asociado a la cita)',
    observaciones               VARCHAR(100),
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_cita_codigo (codigo_cita),
    INDEX   idx_cita_paciente (paciente_id),
    INDEX   idx_cita_medico (medico_id),
    INDEX   idx_cita_fecha (fecha_cita),
    INDEX   idx_cita_estado (estado_cita),
    CONSTRAINT fk_cita_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_cita_medico
        FOREIGN KEY (medico_id) REFERENCES medico(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_cita_servicio
        FOREIGN KEY (servicio_medico_id) REFERENCES servicio_medico(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_cita_pago
        FOREIGN KEY (pago_id) REFERENCES pago(id)
        ON DELETE SET NULL ON UPDATE CASCADE
);
 
CREATE TABLE historia_clinica (
    id                  INT             AUTO_INCREMENT,
    paciente_id         INT             NOT NULL        								COMMENT 'FK → paciente.id',
    fecha_apertura      DATETIME        NOT NULL 		DEFAULT CURRENT_TIMESTAMP,
	antecedente_medico  ENUM(
                                'PATOLOGICO',
                                'NO_PATOLOGICO',
                                'MEDICAMENTOS',
								'NINGUNO'
                            ) NOT NULL,
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_hc_paciente (paciente_id) COMMENT 'Un paciente tiene una sola historia clínica',
    CONSTRAINT fk_hc_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
 
CREATE TABLE atencion_medica (
    id                          INT             AUTO_INCREMENT,
    cita_asociada_id            INT             NOT NULL        COMMENT 'FK → cita_medica.id',
    triaje_id                   INT             NOT NULL        COMMENT 'FK → triaje.id (paciente debe pasar por triaje )',
    historia_clinica_id         INT             NULL            COMMENT 'FK → historia_clinica.id',
    analisis                    VARCHAR(100)    NULL            DEFAULT 'Sin motivo detallado' COMMENT 'Anamnesis / motivo de consulta',
    indicaciones                VARCHAR(100)    NULL,
    fecha_hora                  DATETIME        NOT NULL        DEFAULT CURRENT_TIMESTAMP,
    completada                  BOOLEAN         NOT NULL        DEFAULT FALSE,
 
    PRIMARY KEY (id),
    INDEX   idx_am_cita (cita_asociada_id),
    INDEX   idx_am_hc (historia_clinica_id),
    INDEX   idx_am_triaje(triaje_id),
    
    CONSTRAINT fk_am_cita
        FOREIGN KEY (cita_asociada_id) REFERENCES cita_medica(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_am_triaje
        FOREIGN KEY (triaje_id) REFERENCES triaje(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_am_hc
        FOREIGN KEY (historia_clinica_id) REFERENCES historia_clinica(id)
        ON DELETE SET NULL ON UPDATE CASCADE
);
 
CREATE TABLE diagnostico_cie10 (
    id                          INT             AUTO_INCREMENT, 
    codigo                      VARCHAR(10)     NOT NULL,
    descripcion                 VARCHAR(250)    NOT NULL,
    categoria                   VARCHAR(100)    NULL,	
    
    PRIMARY KEY (id),
    UNIQUE  KEY uq_codigo_diag (codigo)
);
 
CREATE TABLE diagnostico_atencion (
    id                          INT             AUTO_INCREMENT, 
    atencion_id                 INT             NOT NULL        COMMENT 'FK → atencion_medica.id (Corregido a INT)',
    diagnostico_id              INT             NOT NULL        COMMENT 'FK → diagnostico_cie10.id (Corregido a INT)',
    observaciones               VARCHAR(100)    NULL,
    
    PRIMARY KEY (id),
    INDEX   idx_da_atencion (atencion_id),
    INDEX   idx_da_diagnostico (diagnostico_id),
    
    CONSTRAINT fk_da_atd
        FOREIGN KEY (atencion_id) REFERENCES atencion_medica(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_da_digat
        FOREIGN KEY (diagnostico_id) REFERENCES diagnostico_cie10(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
 

CREATE TABLE receta (
    id                  INT             AUTO_INCREMENT,
    atencion_medica_id  INT             NOT NULL        				COMMENT 'FK → atencion_medica.id (vínculo de que sin una atencion no hay receta)',
    fecha_creacion 		DATETIME 		DEFAULT CURRENT_TIMESTAMP,
 
    PRIMARY KEY (id),
    INDEX   idx_receta_atencion (atencion_medica_id),
    CONSTRAINT fk_receta_atencion
        FOREIGN KEY (atencion_medica_id) REFERENCES atencion_medica(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);
 
CREATE TABLE medicamento (
    id                      INT             AUTO_INCREMENT,
    nombre_medicamento      VARCHAR(200)    NOT NULL,
    presentacion            VARCHAR(100)    DEFAULT 'Estándar'		COMMENT 'Ej: jarabe, ampolla, tableta',
	concentracion 			VARCHAR(100)    NOT NULL 				COMMENT 'Ej: 200mg, 500mg',
 
    PRIMARY KEY (id)
);
 
CREATE TABLE medicamento_recetado (
    id_medicamento          INT             NOT NULL,
    id_receta               INT             NOT NULL        COMMENT 'FK → receta.id',
    dosis                   VARCHAR(200)    NOT NULL,
    duracion_tratamiento    VARCHAR(200)    DEFAULT 'Según indicaciones',
 
    PRIMARY KEY (id_medicamento, id_receta),
    INDEX   idx_mr_receta (id_receta),
    CONSTRAINT fk_mr_receta
        FOREIGN KEY (id_receta) REFERENCES receta(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX   idx_mr_medicamento (id_medicamento),
    CONSTRAINT fk_mr_medicamento
        FOREIGN KEY (id_medicamento) REFERENCES medicamento(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
 
CREATE TABLE orden_laboratorio (
    id                          INT             AUTO_INCREMENT,
    codigo_orden                VARCHAR(50)     NOT NULL,
    paciente_id                 INT             NOT NULL        COMMENT 'FK → paciente.id',
    medico_solicitante_id       INT             NOT NULL        COMMENT 'FK → medico.id',
    examen_id                   INT             NOT NULL        COMMENT 'FK → examen_laboratorio.id (CTI)',
    estado_muestra              ENUM(
                                    'MUESTRA_TOMADA',
                                    'ENVIADA_A_LABORATORIO',
                                    'RESULTADO_RECIBIDO',
                                    'ENTREGADA_AL_PACIENTE','PENDIENTE_TOMA'
                                ) NOT NULL DEFAULT 'PENDIENTE_TOMA',
    ruta_pdf_resultado          VARCHAR(500)    COMMENT 'URL/ruta del PDF con resultado',
    fecha_toma_muestra          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_resultado             DATETIME,
    entregado_impreso           BOOLEAN         NOT NULL DEFAULT FALSE,
    atencion_medica_id          INT                             COMMENT 'FK → atencion_medica.id (vínculo opcional)',
 
    PRIMARY KEY (id),
    UNIQUE  KEY uq_ol_codigo (codigo_orden),
    INDEX   idx_ol_paciente (paciente_id),
    INDEX   idx_ol_medico (medico_solicitante_id),
    INDEX   idx_ol_estado (estado_muestra),
    CONSTRAINT fk_ol_paciente
        FOREIGN KEY (paciente_id) REFERENCES paciente(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ol_medico
        FOREIGN KEY (medico_solicitante_id) REFERENCES medico(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ol_examen
        FOREIGN KEY (examen_id) REFERENCES examen_laboratorio(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ol_atencion
        FOREIGN KEY (atencion_medica_id) REFERENCES atencion_medica(id)
        ON DELETE SET NULL ON UPDATE CASCADE
);
-- #####################################################################
-- ##  02_procedures.sql
-- #####################################################################
-- =====================================================================
--  02_procedures.sql  —  Todos los stored procedures
--  = PROCEDURES_CRUD_2.sql (sin DEFINER=`admin`@`%`, para que cargue con
--    cualquier usuario) + procedures de autenticación al final.
-- =====================================================================
USE vizzval;


DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM atencion_medica WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_insertar`(
    IN  p_cita_asociada_id      INT,
    IN  p_triaje_id             INT,
    IN  p_historia_clinica_id   INT,
    IN  p_analisis              VARCHAR(100),
    IN  p_indicaciones          VARCHAR(100),
    IN  p_fecha_hora            DATETIME,
    IN  p_completada            BOOLEAN,
    OUT p_id                    INT
)
BEGIN
    INSERT INTO atencion_medica (
        cita_asociada_id, triaje_id, historia_clinica_id,
        analisis, indicaciones, fecha_hora, completada
    )
    VALUES (
        p_cita_asociada_id, p_triaje_id, p_historia_clinica_id,
        p_analisis, p_indicaciones, p_fecha_hora, p_completada
    );
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_listar`()
BEGIN
    SELECT id, cita_asociada_id, triaje_id, historia_clinica_id,
           analisis, indicaciones, fecha_hora, completada
    FROM atencion_medica;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_listar_por_historia`(
    IN p_historia_clinica_id INT
)
BEGIN
    SELECT id, cita_asociada_id, triaje_id, historia_clinica_id,
           analisis, indicaciones, fecha_hora, completada
    FROM atencion_medica
    WHERE historia_clinica_id = p_historia_clinica_id
    ORDER BY fecha_hora;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_modificar`(
    IN  p_id                    INT,
    IN  p_cita_asociada_id      INT,
    IN  p_triaje_id             INT,
    IN  p_historia_clinica_id   INT,
    IN  p_analisis              VARCHAR(100),
    IN  p_indicaciones          VARCHAR(100),
    IN  p_fecha_hora            DATETIME,
    IN  p_completada            BOOLEAN
)
BEGIN
    UPDATE atencion_medica
    SET cita_asociada_id    = p_cita_asociada_id,
        triaje_id           = p_triaje_id,
        historia_clinica_id = p_historia_clinica_id,
        analisis            = p_analisis,
        indicaciones        = p_indicaciones,
        fecha_hora          = p_fecha_hora,
        completada          = p_completada
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_obtener_por_cita`(
    IN p_cita_id INT
)
BEGIN
    SELECT
        id,
        cita_asociada_id,
        triaje_id,
        historia_clinica_id,
        analisis,
        indicaciones,
        fecha_hora,
        completada
    FROM atencion_medica
    WHERE cita_asociada_id = p_cita_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_atencion_medica_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, cita_asociada_id, triaje_id, historia_clinica_id,
           analisis, indicaciones, fecha_hora, completada
    FROM atencion_medica
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_bloquear_por_paciente`(
    IN p_cita_id INT,
    IN p_paciente_id INT
)
BEGIN
    SELECT
        id,
        codigo_cita,
        paciente_id,
        medico_id,
        servicio_medico_id,
        fecha_cita,
        hora_cita,
        estado_cita,
        pago_id,
        observaciones
    FROM cita_medica
    WHERE id = p_cita_id
      AND paciente_id = p_paciente_id
    FOR UPDATE;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM cita_medica WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_insertar`(
    IN  p_codigo_cita                VARCHAR(50),
    IN  p_paciente_id                INT,
    IN  p_medico_id                  INT,
    IN  p_servicio_medico_id         INT,
    IN  p_fecha_cita                 DATE,
    IN  p_hora_cita                  TIME,
    IN  p_estado_cita                ENUM('PENDIENTE','CONFIRMADA','TRIAJE_REALIZADO','ATENDIDA','CANCELADA','REPROGRAMADA'),
    IN  p_pago_id                    INT,
    IN  p_observaciones              VARCHAR(100),
    OUT p_id                         INT
)
BEGIN
    INSERT INTO cita_medica (
        codigo_cita, paciente_id, medico_id, servicio_medico_id,
        fecha_cita, hora_cita, estado_cita, pago_id, observaciones
    )
    VALUES (
        p_codigo_cita, p_paciente_id, p_medico_id, p_servicio_medico_id,
        p_fecha_cita, p_hora_cita, p_estado_cita, p_pago_id,
         p_observaciones
    );
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_listar`()
BEGIN
    SELECT id, codigo_cita, paciente_id, medico_id, servicio_medico_id,
           fecha_cita, hora_cita, estado_cita, pago_id, observaciones
    FROM cita_medica;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_listar_por_paciente`(
    IN p_paciente_id INT
)
BEGIN
    SELECT
        id,
        codigo_cita,
        paciente_id,
        medico_id,
        servicio_medico_id,
        fecha_cita,
        hora_cita,
        estado_cita,
        pago_id,
        observaciones
    FROM cita_medica
    WHERE paciente_id = p_paciente_id
    ORDER BY fecha_cita DESC, hora_cita DESC, id DESC;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_modificar`(
    IN  p_id                         INT,
    IN  p_codigo_cita                VARCHAR(50),
    IN  p_paciente_id                INT,
    IN  p_medico_id                  INT,
    IN  p_servicio_medico_id         INT,
    IN  p_fecha_cita                 DATE,
    IN  p_hora_cita                  TIME,
    IN  p_estado_cita                ENUM('PENDIENTE','CONFIRMADA','TRIAJE_REALIZADO','ATENDIDA','CANCELADA','REPROGRAMADA'),
    IN  p_pago_id                    INT,
    IN  p_observaciones              VARCHAR(100)
)
BEGIN
    UPDATE cita_medica
    SET codigo_cita                = p_codigo_cita,
        paciente_id                = p_paciente_id,
        medico_id                  = p_medico_id,
        servicio_medico_id         = p_servicio_medico_id,
        fecha_cita                 = p_fecha_cita,
        hora_cita                  = p_hora_cita,
        estado_cita                = p_estado_cita,
        pago_id                    = p_pago_id,
        observaciones              = p_observaciones
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, codigo_cita, paciente_id, medico_id, servicio_medico_id,
           fecha_cita, hora_cita, estado_cita, pago_id,
            observaciones
    FROM cita_medica
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_obtener_proxima_confirmada_por_paciente`(
    IN p_paciente_id INT,
    IN p_fecha DATE,
    IN p_hora TIME
)
BEGIN
    SELECT id, codigo_cita, paciente_id, medico_id, servicio_medico_id,
           fecha_cita, hora_cita, estado_cita, pago_id, observaciones
    FROM cita_medica
    WHERE paciente_id = p_paciente_id
      AND estado_cita = 'CONFIRMADA'
      AND (fecha_cita > p_fecha OR (fecha_cita = p_fecha AND hora_cita >= p_hora))
    ORDER BY fecha_cita ASC, hora_cita ASC
    LIMIT 1;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_cita_medica_obtener_por_id_y_paciente`(
    IN p_cita_id INT,
    IN p_paciente_id INT
)
BEGIN
    SELECT
        id,
        codigo_cita,
        paciente_id,
        medico_id,
        servicio_medico_id,
        fecha_cita,
        hora_cita,
        estado_cita,
        pago_id,
        observaciones
    FROM cita_medica
    WHERE id = p_cita_id
      AND paciente_id = p_paciente_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_consulta_medica_buscar_por_medico`(
    IN p_medico_id INT
)
BEGIN
    SELECT
        id,
        especialidad,
        medico_asignado_id,
        porcentaje_retencion_centro
    FROM consulta_medica
    WHERE medico_asignado_id = p_medico_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_consulta_medica_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM consulta_medica WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_consulta_medica_insertar`(
    IN  p_id                            INT,
    IN  p_especialidad                  ENUM('MEDICINA_GENERAL','CIRUGIA_CARDIOVASCULAR','GINECOLOGIA','TRAUMATOLOGIA','OFTALMOLOGIA','NUTRICION','UROLOGIA','MEDICINA_INTERNA'),
    IN  p_medico_asignado_id            INT,
    IN  p_porcentaje_retencion_centro   DECIMAL(5,4)
)
BEGIN
    INSERT INTO consulta_medica (id, especialidad, medico_asignado_id, porcentaje_retencion_centro)
    VALUES (p_id, p_especialidad, p_medico_asignado_id, p_porcentaje_retencion_centro);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_consulta_medica_listar`()
BEGIN
    SELECT id, especialidad, medico_asignado_id, porcentaje_retencion_centro
    FROM consulta_medica;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_consulta_medica_modificar`(
    IN  p_id                            INT,
    IN  p_especialidad                  ENUM('MEDICINA_GENERAL','CIRUGIA_CARDIOVASCULAR','GINECOLOGIA','TRAUMATOLOGIA','OFTALMOLOGIA','NUTRICION','UROLOGIA','MEDICINA_INTERNA'),
    IN  p_medico_asignado_id            INT,
    IN  p_porcentaje_retencion_centro   DECIMAL(5,4)
)
BEGIN
    UPDATE consulta_medica
    SET especialidad                 = p_especialidad,
        medico_asignado_id           = p_medico_asignado_id,
        porcentaje_retencion_centro  = p_porcentaje_retencion_centro
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_consulta_medica_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, especialidad, medico_asignado_id, porcentaje_retencion_centro
    FROM consulta_medica
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_atencion_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM diagnostico_atencion WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_atencion_insertar`(
    IN  p_atencion_id       INT,
    IN  p_diagnostico_id    INT,
    IN  p_observaciones     VARCHAR(100),
    OUT p_id                INT
)
BEGIN
    INSERT INTO diagnostico_atencion (atencion_id, diagnostico_id, observaciones)
    VALUES (p_atencion_id, p_diagnostico_id, p_observaciones);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_atencion_listar`()
BEGIN
    SELECT id, atencion_id, diagnostico_id, observaciones
    FROM diagnostico_atencion;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_atencion_listar_por_atencion`(
    IN p_atencion_id INT
)
BEGIN
    SELECT id, atencion_id, diagnostico_id, observaciones
    FROM diagnostico_atencion
    WHERE atencion_id = p_atencion_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_atencion_modificar`(
    IN  p_id                INT,
    IN  p_atencion_id       INT,
    IN  p_diagnostico_id    INT,
    IN  p_observaciones     VARCHAR(100)
)
BEGIN
    UPDATE diagnostico_atencion
    SET atencion_id    = p_atencion_id,
        diagnostico_id = p_diagnostico_id,
        observaciones  = p_observaciones
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_atencion_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, atencion_id, diagnostico_id, observaciones
    FROM diagnostico_atencion
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_cie10_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM diagnostico_cie10 WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_cie10_insertar`(
    IN  p_codigo        VARCHAR(10),
    IN  p_descripcion   VARCHAR(250),
    IN  p_categoria     VARCHAR(100),
    OUT p_id            INT
)
BEGIN
    INSERT INTO diagnostico_cie10 (codigo, descripcion, categoria)
    VALUES (p_codigo, p_descripcion, p_categoria);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_cie10_listar`()
BEGIN
    SELECT id, codigo, descripcion, categoria
    FROM diagnostico_cie10;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_cie10_modificar`(
    IN  p_id            INT,
    IN  p_codigo        VARCHAR(10),
    IN  p_descripcion   VARCHAR(250),
    IN  p_categoria     VARCHAR(100)
)
BEGIN
    UPDATE diagnostico_cie10
    SET codigo      = p_codigo,
        descripcion = p_descripcion,
        categoria   = p_categoria
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_diagnostico_cie10_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, codigo, descripcion, categoria
    FROM diagnostico_cie10
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_empleado_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM empleado WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_empleado_existe_por_codigo`(
    IN p_codigo_empleado VARCHAR(50),
    IN p_excluir_id INT
)
BEGIN
    SELECT EXISTS(
        SELECT 1 FROM empleado
        WHERE codigo_empleado = p_codigo_empleado
          AND (p_excluir_id = 0 OR id <> p_excluir_id)
    ) AS existe;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_empleado_insertar`(
    IN  p_id                INT,
    IN  p_codigo_empleado   VARCHAR(50),
    IN  p_sueldo_base       DECIMAL(10,2),
    IN  p_fecha_ingreso     DATE
)
BEGIN
    INSERT INTO empleado (id, codigo_empleado, sueldo_base, fecha_ingreso)
    VALUES (p_id, p_codigo_empleado, p_sueldo_base, p_fecha_ingreso);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_empleado_listar`()
BEGIN
    SELECT id, codigo_empleado, sueldo_base, fecha_ingreso
    FROM empleado;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_empleado_modificar`(
    IN  p_id                INT,
    IN  p_codigo_empleado   VARCHAR(50),
    IN  p_sueldo_base       DECIMAL(10,2),
    IN  p_fecha_ingreso     DATE
)
BEGIN
    UPDATE empleado
    SET codigo_empleado = p_codigo_empleado,
        sueldo_base     = p_sueldo_base,
        fecha_ingreso   = p_fecha_ingreso
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_empleado_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, codigo_empleado, sueldo_base, fecha_ingreso
    FROM empleado
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_examen_laboratorio_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM examen_laboratorio WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_examen_laboratorio_insertar`(
    IN  p_id                        INT,
    IN  p_indicaciones_preparacion  VARCHAR(255),
    IN  p_laboratorio_convenio_id   INT
)
BEGIN
    INSERT INTO examen_laboratorio (id, indicaciones_preparacion, laboratorio_convenio_id)
    VALUES (p_id, p_indicaciones_preparacion, p_laboratorio_convenio_id);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_examen_laboratorio_listar`()
BEGIN
    SELECT id, indicaciones_preparacion, laboratorio_convenio_id
    FROM examen_laboratorio;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_examen_laboratorio_modificar`(
    IN  p_id                        INT,
    IN  p_indicaciones_preparacion  VARCHAR(255),
    IN  p_laboratorio_convenio_id   INT
)
BEGIN
    UPDATE examen_laboratorio
    SET indicaciones_preparacion  = p_indicaciones_preparacion,
        laboratorio_convenio_id  = p_laboratorio_convenio_id
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_examen_laboratorio_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, indicaciones_preparacion, laboratorio_convenio_id
    FROM examen_laboratorio
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_historia_clinica_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM historia_clinica WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_historia_clinica_insertar`(
    IN  p_paciente_id           INT,
    IN  p_fecha_apertura        DATETIME,
    IN  p_antecedente_medico    ENUM('PATOLOGICO','NO_PATOLOGICO','MEDICAMENTOS','NINGUNO'),
    OUT p_id                    INT
)
BEGIN
    INSERT INTO historia_clinica (paciente_id, fecha_apertura, antecedente_medico)
    VALUES (p_paciente_id, p_fecha_apertura, p_antecedente_medico);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_historia_clinica_listar`()
BEGIN
    SELECT id, paciente_id, fecha_apertura, antecedente_medico
    FROM historia_clinica;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_historia_clinica_modificar`(
    IN  p_id                    INT,
    IN  p_paciente_id           INT,
    IN  p_fecha_apertura        DATETIME,
    IN  p_antecedente_medico    ENUM('PATOLOGICO','NO_PATOLOGICO','MEDICAMENTOS','NINGUNO')
)
BEGIN
    UPDATE historia_clinica
    SET paciente_id        = p_paciente_id,
        fecha_apertura     = p_fecha_apertura,
        antecedente_medico = p_antecedente_medico
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_historia_clinica_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, paciente_id, fecha_apertura, antecedente_medico
    FROM historia_clinica
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_historia_clinica_obtener_por_paciente`(
    IN p_paciente_id INT
)
BEGIN
    SELECT id, paciente_id, fecha_apertura, antecedente_medico
    FROM historia_clinica
    WHERE paciente_id = p_paciente_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_bloquear_por_id`(
    IN p_horario_id INT
)
BEGIN
    SELECT
        id,
        medico_id,
        fecha,
        hora_inicio,
        hora_fin,
        esta_reservado
    FROM horario_disponibilidad
    WHERE id = p_horario_id
    FOR UPDATE;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_buscar_solape`(
    IN p_medico_id INT,
    IN p_fecha DATE,
    IN p_hora_inicio TIME,
    IN p_hora_fin TIME,
    IN p_excluir_id INT
)
BEGIN
    SELECT id, medico_id, fecha, hora_inicio, hora_fin, esta_reservado
    FROM horario_disponibilidad
    WHERE medico_id = p_medico_id
      AND fecha = p_fecha
      AND (p_excluir_id = 0 OR id <> p_excluir_id)
      AND (
          (hora_inicio < p_hora_fin AND hora_fin > p_hora_inicio)
      )
    LIMIT 1;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM horario_disponibilidad WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_insertar`(
    IN  p_medico_id         INT,
    IN  p_fecha             DATE,
    IN  p_hora_inicio       TIME,
    IN  p_hora_fin          TIME,
    IN  p_esta_reservado    BOOLEAN,
    OUT p_id                INT
)
BEGIN
    INSERT INTO horario_disponibilidad (medico_id, fecha, hora_inicio, hora_fin, esta_reservado)
    VALUES (p_medico_id, p_fecha, p_hora_inicio, p_hora_fin, p_esta_reservado);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_liberar`(
    IN p_horario_id INT
)
BEGIN
    UPDATE horario_disponibilidad
    SET esta_reservado = FALSE
    WHERE id = p_horario_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_listar`()
BEGIN
    SELECT id, medico_id, fecha, hora_inicio, hora_fin, esta_reservado
    FROM horario_disponibilidad;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_listar_disponibles_por_medico_fecha`(
    IN p_medico_id INT,
    IN p_fecha DATE
)
BEGIN
    SELECT
        id,
        medico_id,
        fecha,
        hora_inicio,
        hora_fin,
        esta_reservado
    FROM horario_disponibilidad
    WHERE medico_id = p_medico_id
      AND fecha = p_fecha
      AND esta_reservado = FALSE
    ORDER BY hora_inicio, id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_listar_por_medico`(
    IN p_medico_id INT
)
BEGIN
    SELECT id, medico_id, fecha, hora_inicio, hora_fin, esta_reservado
    FROM horario_disponibilidad
    WHERE medico_id = p_medico_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_listar_por_medico_fecha`(
    IN p_medico_id INT,
    IN p_fecha DATE
)
BEGIN
    SELECT
        id,
        medico_id,
        fecha,
        hora_inicio,
        hora_fin,
        esta_reservado
    FROM horario_disponibilidad
    WHERE medico_id = p_medico_id
      AND fecha = p_fecha
    ORDER BY hora_inicio, id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_modificar`(
    IN  p_id                INT,
    IN  p_medico_id         INT,
    IN  p_fecha             DATE,
    IN  p_hora_inicio       TIME,
    IN  p_hora_fin          TIME,
    IN  p_esta_reservado    BOOLEAN
)
BEGIN
    UPDATE horario_disponibilidad
    SET medico_id      = p_medico_id,
        fecha          = p_fecha,
        hora_inicio    = p_hora_inicio,
        hora_fin       = p_hora_fin,
        esta_reservado = p_esta_reservado
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, medico_id, fecha, hora_inicio, hora_fin, esta_reservado
    FROM horario_disponibilidad
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_horario_disponibilidad_reservar_si_libre`(
    IN p_horario_id INT
)
BEGIN
    UPDATE horario_disponibilidad
    SET esta_reservado = TRUE
    WHERE id = p_horario_id
      AND esta_reservado = FALSE;

    SELECT ROW_COUNT() AS filas;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_laboratorio_externo_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM laboratorio_externo WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_laboratorio_externo_insertar`(
    IN  p_ruc                   VARCHAR(11),
    IN  p_razon_social          VARCHAR(200),
    IN  p_direccion             VARCHAR(300),
    IN  p_telefono              VARCHAR(20),
    IN  p_es_proveedor_exclusivo BOOLEAN,
    OUT p_id                    INT
)
BEGIN
    INSERT INTO laboratorio_externo (ruc, razon_social, direccion, telefono, es_proveedor_exclusivo)
    VALUES (p_ruc, p_razon_social, p_direccion, p_telefono, p_es_proveedor_exclusivo);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_laboratorio_externo_listar`()
BEGIN
    SELECT id, ruc, razon_social, direccion, telefono, es_proveedor_exclusivo
    FROM laboratorio_externo;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_laboratorio_externo_modificar`(
    IN  p_id                    INT,
    IN  p_ruc                   VARCHAR(11),
    IN  p_razon_social          VARCHAR(200),
    IN  p_direccion             VARCHAR(300),
    IN  p_telefono              VARCHAR(20),
    IN  p_es_proveedor_exclusivo BOOLEAN
)
BEGIN
    UPDATE laboratorio_externo
    SET ruc                    = p_ruc,
        razon_social           = p_razon_social,
        direccion              = p_direccion,
        telefono               = p_telefono,
        es_proveedor_exclusivo = p_es_proveedor_exclusivo
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_laboratorio_externo_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, ruc, razon_social, direccion, telefono, es_proveedor_exclusivo
    FROM laboratorio_externo
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM medicamento WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_insertar`(
    IN  p_nombre_medicamento    VARCHAR(200),
    IN  p_presentacion          VARCHAR(100),
    IN  p_concentracion         VARCHAR(100),
    OUT p_id                    INT
)
BEGIN
    INSERT INTO medicamento (nombre_medicamento, presentacion, concentracion)
    VALUES (p_nombre_medicamento, p_presentacion, p_concentracion);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_listar`()
BEGIN
    SELECT id, nombre_medicamento, presentacion, concentracion
    FROM medicamento;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_modificar`(
    IN  p_id                    INT,
    IN  p_nombre_medicamento    VARCHAR(200),
    IN  p_presentacion          VARCHAR(100),
    IN  p_concentracion         VARCHAR(100)
)
BEGIN
    UPDATE medicamento
    SET nombre_medicamento = p_nombre_medicamento,
        presentacion       = p_presentacion,
        concentracion      = p_concentracion
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, nombre_medicamento, presentacion, concentracion
    FROM medicamento
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_eliminar`(
    IN  p_id_medicamento    INT,
    IN  p_id_receta         INT
)
BEGIN
    DELETE FROM medicamento_recetado
    WHERE id_medicamento = p_id_medicamento
      AND id_receta      = p_id_receta;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_eliminar_por_receta`(
    IN p_id_receta INT
)
BEGIN
    DELETE FROM medicamento_recetado
    WHERE id_receta = p_id_receta;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_insertar`(
    IN  p_id_medicamento        INT,
    IN  p_id_receta             INT,
    IN  p_dosis                 VARCHAR(200),
    IN  p_duracion_tratamiento  VARCHAR(200)
)
BEGIN
    INSERT INTO medicamento_recetado (id_medicamento, id_receta, dosis, duracion_tratamiento)
    VALUES (p_id_medicamento, p_id_receta, p_dosis, p_duracion_tratamiento);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_listar`()
BEGIN
    SELECT id_medicamento, id_receta, dosis, duracion_tratamiento
    FROM medicamento_recetado;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_listar_por_receta`(
    IN p_id_receta INT
)
BEGIN
    SELECT id_medicamento, id_receta, dosis, duracion_tratamiento
    FROM medicamento_recetado
    WHERE id_receta = p_id_receta;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_modificar`(
    IN  p_id_medicamento        INT,
    IN  p_id_receta             INT,
    IN  p_dosis                 VARCHAR(200),
    IN  p_duracion_tratamiento  VARCHAR(200)
)
BEGIN
    UPDATE medicamento_recetado
    SET dosis                = p_dosis,
        duracion_tratamiento = p_duracion_tratamiento
    WHERE id_medicamento = p_id_medicamento
      AND id_receta      = p_id_receta;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medicamento_recetado_obtener_por_id`(
    IN  p_id_medicamento    INT,
    IN  p_id_receta         INT
)
BEGIN
    SELECT id_medicamento, id_receta, dosis, duracion_tratamiento
    FROM medicamento_recetado
    WHERE id_medicamento = p_id_medicamento
      AND id_receta      = p_id_receta;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM medico WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_especialista_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM medico_especialista WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_especialista_insertar`(
    IN  p_id                        INT,
    IN  p_es_freelance              BOOLEAN,
    IN  p_porcentaje_honorario      DECIMAL(5,4),
    IN  p_honorarios_acumulados_mes DECIMAL(10,2)
)
BEGIN
    INSERT INTO medico_especialista (id, es_freelance, porcentaje_honorario, honorarios_acumulados_mes)
    VALUES (p_id, p_es_freelance, p_porcentaje_honorario, p_honorarios_acumulados_mes);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_especialista_listar`()
BEGIN
    SELECT id, es_freelance, porcentaje_honorario, honorarios_acumulados_mes
    FROM medico_especialista;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_especialista_listar_por_especialidad`(
    IN p_especialidad VARCHAR(100)
)
BEGIN
    SELECT
        me.id,
        me.es_freelance,
        me.porcentaje_honorario,
        me.honorarios_acumulados_mes
    FROM medico_especialista me
    INNER JOIN medico m
        ON m.id = me.id
    WHERE m.especialidad = p_especialidad
    ORDER BY me.id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_especialista_modificar`(
    IN  p_id                        INT,
    IN  p_es_freelance              BOOLEAN,
    IN  p_porcentaje_honorario      DECIMAL(5,4),
    IN  p_honorarios_acumulados_mes DECIMAL(10,2)
)
BEGIN
    UPDATE medico_especialista
    SET es_freelance              = p_es_freelance,
        porcentaje_honorario      = p_porcentaje_honorario,
        honorarios_acumulados_mes = p_honorarios_acumulados_mes
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_especialista_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, es_freelance, porcentaje_honorario, honorarios_acumulados_mes
    FROM medico_especialista
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_general_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM medico_general WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_general_insertar`(
    IN  p_id                        INT,
    IN  p_bono_por_ecografia        DECIMAL(10,2),
    IN  p_cantidad_ecografias_mes   INT
)
BEGIN
    INSERT INTO medico_general (id, bono_por_ecografia, cantidad_ecografias_mes)
    VALUES (p_id, p_bono_por_ecografia, p_cantidad_ecografias_mes);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_general_listar`()
BEGIN
    SELECT id, bono_por_ecografia, cantidad_ecografias_mes
    FROM medico_general;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_general_listar_por_especialidad`(
    IN p_especialidad VARCHAR(100)
)
BEGIN
    SELECT
        mg.id,
        mg.bono_por_ecografia,
        mg.cantidad_ecografias_mes
    FROM medico_general mg
    INNER JOIN medico m
        ON m.id = mg.id
    WHERE m.especialidad = p_especialidad
    ORDER BY mg.id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_general_modificar`(
    IN  p_id                        INT,
    IN  p_bono_por_ecografia        DECIMAL(10,2),
    IN  p_cantidad_ecografias_mes   INT
)
BEGIN
    UPDATE medico_general
    SET bono_por_ecografia      = p_bono_por_ecografia,
        cantidad_ecografias_mes = p_cantidad_ecografias_mes
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_general_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, bono_por_ecografia, cantidad_ecografias_mes
    FROM medico_general
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_insertar`(
    IN  p_id            INT,
    IN  p_cmp           VARCHAR(20),
    IN  p_especialidad  ENUM('MEDICINA_GENERAL','CIRUGIA_CARDIOVASCULAR','GINECOLOGIA','TRAUMATOLOGIA','OFTALMOLOGIA','NUTRICION','UROLOGIA','MEDICINA_INTERNA')
)
BEGIN
    INSERT INTO medico (id, cmp, especialidad)
    VALUES (p_id, p_cmp, p_especialidad);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_listar`()
BEGIN
    SELECT id, cmp, especialidad
    FROM medico;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_modificar`(
    IN  p_id            INT,
    IN  p_cmp           VARCHAR(20),
    IN  p_especialidad  ENUM('MEDICINA_GENERAL','CIRUGIA_CARDIOVASCULAR','GINECOLOGIA','TRAUMATOLOGIA','OFTALMOLOGIA','NUTRICION','UROLOGIA','MEDICINA_INTERNA')
)
BEGIN
    UPDATE medico
    SET cmp          = p_cmp,
        especialidad = p_especialidad
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_medico_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, cmp, especialidad
    FROM medico
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM orden_laboratorio WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_insertar`(
    IN  p_codigo_orden          VARCHAR(50),
    IN  p_paciente_id           INT,
    IN  p_medico_solicitante_id INT,
    IN  p_examen_id             INT,
    IN  p_estado_muestra        ENUM('MUESTRA_TOMADA','ENVIADA_A_LABORATORIO','RESULTADO_RECIBIDO','ENTREGADA_AL_PACIENTE','PENDIENTE_TOMA'),
    IN  p_ruta_pdf_resultado    VARCHAR(500),
    IN  p_fecha_toma_muestra    DATETIME,
    IN  p_fecha_resultado       DATETIME,
    IN  p_entregado_impreso     BOOLEAN,
    IN  p_atencion_medica_id    INT,
    OUT p_id                    INT
)
BEGIN
    INSERT INTO orden_laboratorio (codigo_orden, paciente_id, medico_solicitante_id, examen_id,
                                   estado_muestra, ruta_pdf_resultado, fecha_toma_muestra,
                                   fecha_resultado, entregado_impreso, atencion_medica_id)
    VALUES (p_codigo_orden, p_paciente_id, p_medico_solicitante_id, p_examen_id,
            p_estado_muestra, p_ruta_pdf_resultado, p_fecha_toma_muestra,
            p_fecha_resultado, p_entregado_impreso, p_atencion_medica_id);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_listar`()
BEGIN
    SELECT id, codigo_orden, paciente_id, medico_solicitante_id, examen_id,
           estado_muestra, ruta_pdf_resultado, fecha_toma_muestra,
           fecha_resultado, entregado_impreso, atencion_medica_id
    FROM orden_laboratorio;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_listar_por_paciente`(
    IN p_paciente_id INT
)
BEGIN
    SELECT id, codigo_orden, paciente_id, medico_solicitante_id, examen_id,
           estado_muestra, ruta_pdf_resultado, fecha_toma_muestra, fecha_resultado,
           entregado_impreso, atencion_medica_id
    FROM orden_laboratorio
    WHERE paciente_id = p_paciente_id
    ORDER BY id DESC;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_modificar`(
    IN  p_id                    INT,
    IN  p_codigo_orden          VARCHAR(50),
    IN  p_paciente_id           INT,
    IN  p_medico_solicitante_id INT,
    IN  p_examen_id             INT,
    IN  p_estado_muestra        ENUM('MUESTRA_TOMADA','ENVIADA_A_LABORATORIO','RESULTADO_RECIBIDO','ENTREGADA_AL_PACIENTE','PENDIENTE_TOMA'),
    IN  p_ruta_pdf_resultado    VARCHAR(500),
    IN  p_fecha_toma_muestra    DATETIME,
    IN  p_fecha_resultado       DATETIME,
    IN  p_entregado_impreso     BOOLEAN,
    IN  p_atencion_medica_id    INT
)
BEGIN
    UPDATE orden_laboratorio
    SET codigo_orden          = p_codigo_orden,
        paciente_id           = p_paciente_id,
        medico_solicitante_id = p_medico_solicitante_id,
        examen_id             = p_examen_id,
        estado_muestra        = p_estado_muestra,
        ruta_pdf_resultado    = p_ruta_pdf_resultado,
        fecha_toma_muestra    = p_fecha_toma_muestra,
        fecha_resultado       = p_fecha_resultado,
        entregado_impreso     = p_entregado_impreso,
        atencion_medica_id    = p_atencion_medica_id
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_obtener_por_codigo_y_paciente`(
    IN p_codigo VARCHAR(50),
    IN p_paciente_id INT
)
BEGIN
    SELECT id, codigo_orden, paciente_id, medico_solicitante_id, examen_id,
           estado_muestra, ruta_pdf_resultado, fecha_toma_muestra, fecha_resultado,
           entregado_impreso, atencion_medica_id
    FROM orden_laboratorio
    WHERE codigo_orden = p_codigo
      AND paciente_id = p_paciente_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_orden_laboratorio_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, codigo_orden, paciente_id, medico_solicitante_id, examen_id,
           estado_muestra, ruta_pdf_resultado, fecha_toma_muestra,
           fecha_resultado, entregado_impreso, atencion_medica_id
    FROM orden_laboratorio
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_paciente_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM paciente WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_paciente_insertar`(
    IN  p_id                    INT,
    IN  p_contacto_emergencia   VARCHAR(100)
)
BEGIN
    INSERT INTO paciente (id, contacto_emergencia)
    VALUES (p_id, p_contacto_emergencia);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_paciente_listar`()
BEGIN
    SELECT id, contacto_emergencia
    FROM paciente;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_paciente_modificar`(
    IN  p_id                    INT,
    IN  p_contacto_emergencia   VARCHAR(100)
)
BEGIN
    UPDATE paciente
    SET contacto_emergencia = p_contacto_emergencia
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_paciente_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, contacto_emergencia
    FROM paciente
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM pago WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_insertar`(
    IN  p_codigo_transaccion    VARCHAR(50),
    IN  p_monto_total           DECIMAL(10,2),
    IN  p_monto_reserva         DECIMAL(10,2),
    IN  p_monto_descuento       DECIMAL(10,2),
    IN  p_metodo_pago           ENUM('YAPE','PLIN','EFECTIVO','TARJETA','TRANSFERENCIA'),
    IN  p_estado_pago           ENUM('PENDIENTE','EN_VERIFICACION','ADELANTO_PAGADO','PAGADO_TOTAL','POR_REEMBOLSAR','REEMBOLSADO','RECHAZADO'),
    IN  p_referencia_operacion  VARCHAR(100),
    IN  p_comprobante_hash      VARCHAR(64),
    IN  p_comprobante_url       VARCHAR(500),
    IN  p_razon_caso            ENUM('NINGUNO','PAGO_NO_CONFIRMADO','DEVOLUCION_PENDIENTE','RECLAMO_PACIENTE','RESERVA_VENCIDA_CON_PAGO','OPERACION_DUPLICADA'),
    IN  p_fecha_pago            DATETIME,
    IN  p_fecha_limite          DATETIME,
    OUT p_id                    INT
)
BEGIN
    INSERT INTO pago (codigo_transaccion, monto_total, monto_reserva, monto_descuento,
                      metodo_pago, estado_pago, referencia_operacion, comprobante_hash,
                      comprobante_url, razon_caso, fecha_pago, fecha_limite_verificacion)
    VALUES (p_codigo_transaccion, p_monto_total, p_monto_reserva, p_monto_descuento,
            p_metodo_pago, p_estado_pago, p_referencia_operacion, p_comprobante_hash,
            p_comprobante_url, IFNULL(p_razon_caso, 'NINGUNO'), p_fecha_pago, p_fecha_limite);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_listar`()
BEGIN
    SELECT id, codigo_transaccion, monto_total, monto_reserva, monto_descuento,
           metodo_pago, estado_pago, referencia_operacion, comprobante_hash,
           comprobante_url, razon_caso, fecha_pago, fecha_limite_verificacion,
           admin_revisor_id, fecha_revision, nota_revision, monto_reembolsado, fecha_reembolso
    FROM pago
    ORDER BY fecha_pago DESC;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_modificar`(
    IN  p_id                    INT,
    IN  p_codigo_transaccion    VARCHAR(50),
    IN  p_monto_total           DECIMAL(10,2),
    IN  p_monto_reserva         DECIMAL(10,2),
    IN  p_monto_descuento       DECIMAL(10,2),
    IN  p_metodo_pago           ENUM('YAPE','PLIN','EFECTIVO','TARJETA','TRANSFERENCIA'),
    IN  p_estado_pago           ENUM('PENDIENTE','EN_VERIFICACION','ADELANTO_PAGADO','PAGADO_TOTAL','POR_REEMBOLSAR','REEMBOLSADO','RECHAZADO'),
    IN  p_referencia_operacion  VARCHAR(100),
    IN  p_comprobante_hash      VARCHAR(64),
    IN  p_comprobante_url       VARCHAR(500),
    IN  p_razon_caso            ENUM('NINGUNO','PAGO_NO_CONFIRMADO','DEVOLUCION_PENDIENTE','RECLAMO_PACIENTE','RESERVA_VENCIDA_CON_PAGO','OPERACION_DUPLICADA'),
    IN  p_fecha_pago            DATETIME,
    IN  p_fecha_limite          DATETIME,
    IN  p_admin_revisor_id      INT,
    IN  p_fecha_revision        DATETIME,
    IN  p_nota_revision         VARCHAR(255),
    IN  p_monto_reembolsado     DECIMAL(10,2),
    IN  p_fecha_reembolso       DATETIME
)
BEGIN
    UPDATE pago
    SET codigo_transaccion        = p_codigo_transaccion,
        monto_total               = p_monto_total,
        monto_reserva             = p_monto_reserva,
        monto_descuento           = p_monto_descuento,
        metodo_pago               = p_metodo_pago,
        estado_pago               = p_estado_pago,
        referencia_operacion      = p_referencia_operacion,
        comprobante_hash          = p_comprobante_hash,
        comprobante_url           = p_comprobante_url,
        razon_caso                = p_razon_caso,
        fecha_pago                = p_fecha_pago,
        fecha_limite_verificacion = p_fecha_limite,
        admin_revisor_id          = p_admin_revisor_id,
        fecha_revision            = p_fecha_revision,
        nota_revision             = p_nota_revision,
        monto_reembolsado         = p_monto_reembolsado,
        fecha_reembolso           = p_fecha_reembolso
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, codigo_transaccion, monto_total, monto_reserva, monto_descuento,
           metodo_pago, estado_pago, referencia_operacion, comprobante_hash,
           comprobante_url, razon_caso, fecha_pago, fecha_limite_verificacion,
           admin_revisor_id, fecha_revision, nota_revision, monto_reembolsado, fecha_reembolso
    FROM pago
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_listar_por_estado`(
    IN  p_estado_pago ENUM('PENDIENTE','EN_VERIFICACION','ADELANTO_PAGADO','PAGADO_TOTAL','POR_REEMBOLSAR','REEMBOLSADO','RECHAZADO')
)
BEGIN
    SELECT id, codigo_transaccion, monto_total, monto_reserva, monto_descuento,
           metodo_pago, estado_pago, referencia_operacion, comprobante_hash,
           comprobante_url, razon_caso, fecha_pago, fecha_limite_verificacion,
           admin_revisor_id, fecha_revision, nota_revision, monto_reembolsado, fecha_reembolso
    FROM pago
    WHERE estado_pago = p_estado_pago
    ORDER BY fecha_pago DESC;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_obtener_por_metodo_y_referencia`(
    IN  p_metodo_pago           VARCHAR(50),
    IN  p_referencia_operacion  VARCHAR(100)
)
BEGIN
    SELECT id, codigo_transaccion, monto_total, monto_reserva, monto_descuento,
           metodo_pago, estado_pago, referencia_operacion, comprobante_hash,
           comprobante_url, razon_caso, fecha_pago, fecha_limite_verificacion,
           admin_revisor_id, fecha_revision, nota_revision, monto_reembolsado, fecha_reembolso
    FROM pago
    WHERE metodo_pago = p_metodo_pago
      AND referencia_operacion = p_referencia_operacion
    LIMIT 1;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_pago_obtener_por_hash_comprobante`(
    IN  p_hash VARCHAR(64)
)
BEGIN
    SELECT id, codigo_transaccion, monto_total, monto_reserva, monto_descuento,
           metodo_pago, estado_pago, referencia_operacion, comprobante_hash,
           comprobante_url, razon_caso, fecha_pago, fecha_limite_verificacion,
           admin_revisor_id, fecha_revision, nota_revision, monto_reembolsado, fecha_reembolso
    FROM pago
    WHERE comprobante_hash = p_hash
    LIMIT 1;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_info_pago_clinica_listar`()
BEGIN
    SELECT id, metodo_pago, titular, numero_o_cuenta, banco, instrucciones, politica_devolucion, activo
    FROM info_pago_clinica
    WHERE activo = TRUE;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_info_pago_clinica_obtener_por_metodo`(
    IN p_metodo_pago VARCHAR(50)
)
BEGIN
    SELECT id, metodo_pago, titular, numero_o_cuenta, banco, instrucciones, politica_devolucion, activo
    FROM info_pago_clinica
    WHERE metodo_pago = p_metodo_pago
      AND activo = TRUE
    LIMIT 1;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_persona_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM persona WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_persona_existe_por_dni`(
    IN p_dni VARCHAR(8),
    IN p_excluir_id INT
)
BEGIN
    SELECT EXISTS(
        SELECT 1 FROM persona
        WHERE dni = p_dni
          AND (p_excluir_id = 0 OR id <> p_excluir_id)
    ) AS existe;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_persona_insertar`(
    IN  p_tipo_persona      ENUM('PACIENTE','MEDICO_GENERAL','MEDICO_ESPECIALISTA','PERSONAL_ADMINISTRATIVO','PERSONAL_ENFERMERIA'),
    IN  p_dni               CHAR(8),
    IN  p_nombres           VARCHAR(100),
    IN  p_apellidos         VARCHAR(100),
    IN  p_telefono          VARCHAR(20),
    IN  p_correo            VARCHAR(150),
    IN  p_fecha_nacimiento  DATE,
    OUT p_id                INT
)
BEGIN
    INSERT INTO persona (tipo_persona, dni, nombres, apellidos, telefono, correo, fecha_nacimiento)
    VALUES (p_tipo_persona, p_dni, p_nombres, p_apellidos, p_telefono, p_correo, p_fecha_nacimiento);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_persona_listar`()
BEGIN
    SELECT id, tipo_persona, dni, nombres, apellidos, telefono, correo, fecha_nacimiento
    FROM persona;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_persona_modificar`(
    IN  p_id                INT,
    IN  p_tipo_persona      ENUM('PACIENTE','MEDICO_GENERAL','MEDICO_ESPECIALISTA','PERSONAL_ADMINISTRATIVO','PERSONAL_ENFERMERIA'),
    IN  p_dni               CHAR(8),
    IN  p_nombres           VARCHAR(100),
    IN  p_apellidos         VARCHAR(100),
    IN  p_telefono          VARCHAR(20),
    IN  p_correo            VARCHAR(150),
    IN  p_fecha_nacimiento  DATE
)
BEGIN
    UPDATE persona
    SET tipo_persona     = p_tipo_persona,
        dni              = p_dni,
        nombres          = p_nombres,
        apellidos        = p_apellidos,
        telefono         = p_telefono,
        correo           = p_correo,
        fecha_nacimiento = p_fecha_nacimiento
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_persona_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, tipo_persona, dni, nombres, apellidos, telefono, correo, fecha_nacimiento
    FROM persona
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_administrativo_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM personal_administrativo WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_administrativo_insertar`(
    IN  p_id                    INT,
    IN  p_cargo                 ENUM('GERENTE_GENERAL','DIRECTOR_MEDICO','ADMINISTRADOR','SECRETARIA','ENFERMERA_JEFE'),
    IN  p_bonificacion_gestion  DECIMAL(10,2)
)
BEGIN
    INSERT INTO personal_administrativo (id, cargo, bonificacion_gestion)
    VALUES (p_id, p_cargo, p_bonificacion_gestion);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_administrativo_listar`()
BEGIN
    SELECT id, cargo, bonificacion_gestion
    FROM personal_administrativo;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_administrativo_modificar`(
    IN  p_id                    INT,
    IN  p_cargo                 ENUM('GERENTE_GENERAL','DIRECTOR_MEDICO','ADMINISTRADOR','SECRETARIA','ENFERMERA_JEFE'),
    IN  p_bonificacion_gestion  DECIMAL(10,2)
)
BEGIN
    UPDATE personal_administrativo
    SET cargo                = p_cargo,
        bonificacion_gestion = p_bonificacion_gestion
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_administrativo_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, cargo, bonificacion_gestion
    FROM personal_administrativo
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_enfermeria_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM personal_enfermeria WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_enfermeria_insertar`(
    IN  p_id                INT,
    IN  p_colegiatura_cep   VARCHAR(30),
    IN  p_turno_asignado    VARCHAR(30)
)
BEGIN
    INSERT INTO personal_enfermeria (id, colegiatura_cep, turno_asignado)
    VALUES (p_id, p_colegiatura_cep, p_turno_asignado);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_enfermeria_listar`()
BEGIN
    SELECT id, colegiatura_cep, turno_asignado
    FROM personal_enfermeria;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_enfermeria_modificar`(
    IN  p_id                INT,
    IN  p_colegiatura_cep   VARCHAR(30),
    IN  p_turno_asignado    VARCHAR(30)
)
BEGIN
    UPDATE personal_enfermeria
    SET colegiatura_cep = p_colegiatura_cep,
        turno_asignado  = p_turno_asignado
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_personal_enfermeria_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, colegiatura_cep, turno_asignado
    FROM personal_enfermeria
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_cardiovascular_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM procedimiento_cardiovascular WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_cardiovascular_insertar`(
    IN  p_id                        INT,
    IN  p_tipo_curacion             VARCHAR(200),
    IN  p_costo_insumos_especiales  DECIMAL(10,2),
    IN  p_honorario_cirujano        DECIMAL(10,2),
    IN  p_cirujano_responsable_id   INT
)
BEGIN
    INSERT INTO procedimiento_cardiovascular (id, tipo_curacion, costo_insumos_especiales, honorario_cirujano, cirujano_responsable_id)
    VALUES (p_id, p_tipo_curacion, p_costo_insumos_especiales, p_honorario_cirujano, p_cirujano_responsable_id);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_cardiovascular_listar`()
BEGIN
    SELECT id, tipo_curacion, costo_insumos_especiales, honorario_cirujano, cirujano_responsable_id
    FROM procedimiento_cardiovascular;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_cardiovascular_modificar`(
    IN  p_id                        INT,
    IN  p_tipo_curacion             VARCHAR(200),
    IN  p_costo_insumos_especiales  DECIMAL(10,2),
    IN  p_honorario_cirujano        DECIMAL(10,2),
    IN  p_cirujano_responsable_id   INT
)
BEGIN
    UPDATE procedimiento_cardiovascular
    SET tipo_curacion             = p_tipo_curacion,
        costo_insumos_especiales  = p_costo_insumos_especiales,
        honorario_cirujano        = p_honorario_cirujano,
        cirujano_responsable_id   = p_cirujano_responsable_id
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_cardiovascular_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, tipo_curacion, costo_insumos_especiales, honorario_cirujano, cirujano_responsable_id
    FROM procedimiento_cardiovascular
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_ecografia_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM procedimiento_ecografia WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_ecografia_insertar`(
    IN  p_id                    INT,
    IN  p_region_anatomica      VARCHAR(100),
    IN  p_costo_insumos_ecografo DECIMAL(10,2),
    IN  p_bonificacion_medico   DECIMAL(10,2),
    IN  p_medico_operador_id    INT
)
BEGIN
    INSERT INTO procedimiento_ecografia (id, region_anatomica, costo_insumos_ecografo, bonificacion_medico, medico_operador_id)
    VALUES (p_id, p_region_anatomica, p_costo_insumos_ecografo, p_bonificacion_medico, p_medico_operador_id);
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_ecografia_listar`()
BEGIN
    SELECT id, region_anatomica, costo_insumos_ecografo, bonificacion_medico, medico_operador_id
    FROM procedimiento_ecografia;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_ecografia_modificar`(
    IN  p_id                    INT,
    IN  p_region_anatomica      VARCHAR(100),
    IN  p_costo_insumos_ecografo DECIMAL(10,2),
    IN  p_bonificacion_medico   DECIMAL(10,2),
    IN  p_medico_operador_id    INT
)
BEGIN
    UPDATE procedimiento_ecografia
    SET region_anatomica       = p_region_anatomica,
        costo_insumos_ecografo = p_costo_insumos_ecografo,
        bonificacion_medico    = p_bonificacion_medico,
        medico_operador_id     = p_medico_operador_id
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_procedimiento_ecografia_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, region_anatomica, costo_insumos_ecografo, bonificacion_medico, medico_operador_id
    FROM procedimiento_ecografia
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_receta_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM receta WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_receta_insertar`(
      IN  p_atencion_medica_id INT,
      IN  p_fecha_creacion     DATE,
      OUT p_id                 INT
  )
BEGIN
      INSERT INTO receta (atencion_medica_id, fecha_creacion)
      VALUES (p_atencion_medica_id, p_fecha_creacion);
      SET p_id = LAST_INSERT_ID();
  END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_receta_listar`()
BEGIN
    SELECT id, atencion_medica_id, fecha_creacion
    FROM receta;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_receta_listar_por_atencion`(
    IN p_atencion_id INT              
)
BEGIN                                 
    SELECT id, atencion_medica_id, fecha_creacion
    FROM receta
    WHERE atencion_medica_id = p_atencion_id;   
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_receta_modificar`(
    IN  p_id                INT,
    IN  p_atencion_medica_id INT,
    IN  p_fecha_creacion    DATE
)
BEGIN
    UPDATE receta
    SET atencion_medica_id = p_atencion_medica_id,
        fecha_creacion    = p_fecha_creacion
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_receta_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, atencion_medica_id, fecha_creacion
    FROM receta
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_reporte_ventas_listar`(
    IN  p_fecha_inicio  DATE,
    IN  p_fecha_fin     DATE
)
BEGIN
    SELECT
        pg.codigo_transaccion                                   AS codigo_transaccion,
        sm.nombre                                               AS nombre_servicio,
        sm.tipo_servicio                                        AS tipo_servicio,
        CASE sm.tipo_servicio
            WHEN 'EXAMEN_LABORATORIO' THEN 'LABORATORIO'
            ELSE m.especialidad
        END                                                     AS especialidad,
        pg.monto_total                                          AS monto_facturado,
        CASE sm.tipo_servicio
            WHEN 'CONSULTA_MEDICA'
                THEN pg.monto_total * cm.porcentaje_retencion_centro
            WHEN 'PROCEDIMIENTO_CARDIOVASCULAR'
                THEN GREATEST(0, pg.monto_total - (pc.costo_insumos_especiales + pc.honorario_cirujano))
            WHEN 'ECOGRAFIA'
                THEN GREATEST(0, pg.monto_total - (pe.costo_insumos_ecografo + pe.bonificacion_medico))
            ELSE 0
        END                                                     AS ganancia_centro_medico,
        CASE sm.tipo_servicio
            WHEN 'CONSULTA_MEDICA'
                THEN pg.monto_total * (1 - cm.porcentaje_retencion_centro)
            WHEN 'PROCEDIMIENTO_CARDIOVASCULAR'
                THEN pc.costo_insumos_especiales + pc.honorario_cirujano
            WHEN 'ECOGRAFIA'
                THEN pe.costo_insumos_ecografo + pe.bonificacion_medico
            ELSE 0
        END                                                     AS costo_operativo_pago_medico,
        DATE(pg.fecha_pago)                                     AS fecha
    FROM pago pg
    INNER JOIN cita_medica  c   ON c.pago_id            = pg.id
    INNER JOIN servicio_medico sm ON sm.id              = c.servicio_medico_id
    INNER JOIN medico       m   ON m.id                 = c.medico_id
    LEFT  JOIN consulta_medica              cm ON cm.id = sm.id
    LEFT  JOIN procedimiento_cardiovascular pc ON pc.id = sm.id
    LEFT  JOIN procedimiento_ecografia      pe ON pe.id = sm.id
    WHERE pg.estado_pago = 'PAGADO_TOTAL'
      AND DATE(pg.fecha_pago) BETWEEN p_fecha_inicio AND p_fecha_fin
    ORDER BY pg.fecha_pago, pg.codigo_transaccion;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_servicio_medico_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM servicio_medico WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_servicio_medico_insertar`(
    IN  p_tipo_servicio ENUM('CONSULTA_MEDICA','PROCEDIMIENTO_CARDIOVASCULAR','EXAMEN_LABORATORIO','ECOGRAFIA'),
    IN  p_codigo        VARCHAR(50),
    IN  p_nombre        VARCHAR(200),
    IN  p_precio_base   DECIMAL(10,2),
    OUT p_id            INT
)
BEGIN
    INSERT INTO servicio_medico (tipo_servicio, codigo, nombre, precio_base)
    VALUES (p_tipo_servicio, p_codigo, p_nombre, p_precio_base);
 
    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_servicio_medico_listar`()
BEGIN
    SELECT id, tipo_servicio, codigo, nombre, precio_base
    FROM servicio_medico;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_servicio_medico_modificar`(
    IN  p_id            INT,
    IN  p_tipo_servicio ENUM('CONSULTA_MEDICA','PROCEDIMIENTO_CARDIOVASCULAR','EXAMEN_LABORATORIO','ECOGRAFIA'),
    IN  p_codigo        VARCHAR(50),
    IN  p_nombre        VARCHAR(200),
    IN  p_precio_base   DECIMAL(10,2)
)
BEGIN
    UPDATE servicio_medico
    SET tipo_servicio = p_tipo_servicio,
        codigo       = p_codigo,
        nombre       = p_nombre,
        precio_base  = p_precio_base
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE `sp_servicio_medico_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, tipo_servicio, codigo, nombre, precio_base
    FROM servicio_medico
    WHERE id = p_id;
END$$
DELIMITER ;




DROP PROCEDURE IF EXISTS `sp_triaje_eliminar`;
DELIMITER $$
CREATE PROCEDURE `sp_triaje_eliminar`(
    IN  p_id INT
)
BEGIN
    DELETE FROM triaje WHERE id = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_triaje_insertar`;
DELIMITER $$
CREATE PROCEDURE `sp_triaje_insertar`(
    IN  p_peso_kg                   DECIMAL(5,2),
    IN  p_talla_metros              DECIMAL(4,2),
    IN  p_presion_arterial          VARCHAR(20),
    IN  p_temperatura_celsius       DECIMAL(4,1),
    IN  p_frecuencia_cardiaca_lpm   INT,
    IN  p_fecha_hora                DATETIME,
    IN  p_enfermero_id              INT,
    IN  p_paciente_id               INT,
    OUT p_id                        INT
)
BEGIN
    INSERT INTO triaje (peso_kg, talla_metros, presion_arterial, temperatura_celsius,
                        frecuencia_cardiaca_lpm, fecha_hora, enfermero_id, paciente_id)
    VALUES (p_peso_kg, p_talla_metros, p_presion_arterial, p_temperatura_celsius,
            p_frecuencia_cardiaca_lpm, p_fecha_hora, p_enfermero_id, p_paciente_id);

    SET p_id = LAST_INSERT_ID();
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_triaje_listar`;
DELIMITER $$
CREATE PROCEDURE `sp_triaje_listar`()
BEGIN
    SELECT id, peso_kg, talla_metros, presion_arterial, temperatura_celsius,
           frecuencia_cardiaca_lpm, fecha_hora, enfermero_id, paciente_id
    FROM triaje
    ORDER BY fecha_hora DESC, id DESC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_triaje_modificar`;
DELIMITER $$
CREATE PROCEDURE `sp_triaje_modificar`(
    IN  p_id                        INT,
    IN  p_peso_kg                   DECIMAL(5,2),
    IN  p_talla_metros              DECIMAL(4,2),
    IN  p_presion_arterial          VARCHAR(20),
    IN  p_temperatura_celsius       DECIMAL(4,1),
    IN  p_frecuencia_cardiaca_lpm   INT,
    IN  p_fecha_hora                DATETIME,
    IN  p_enfermero_id              INT,
    IN  p_paciente_id               INT
)
BEGIN
    UPDATE triaje
    SET peso_kg                 = p_peso_kg,
        talla_metros            = p_talla_metros,
        presion_arterial        = p_presion_arterial,
        temperatura_celsius     = p_temperatura_celsius,
        frecuencia_cardiaca_lpm = p_frecuencia_cardiaca_lpm,
        fecha_hora              = p_fecha_hora,
        enfermero_id            = p_enfermero_id,
        paciente_id             = p_paciente_id
    WHERE id = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS `sp_triaje_obtener_por_id`;
DELIMITER $$
CREATE PROCEDURE `sp_triaje_obtener_por_id`(
    IN  p_id INT
)
BEGIN
    SELECT id, peso_kg, talla_metros, presion_arterial, temperatura_celsius,
           frecuencia_cardiaca_lpm, fecha_hora, enfermero_id, paciente_id
    FROM triaje
    WHERE id = p_id;
END$$
DELIMITER ;



-- =====================================================================
--  AUTENTICACIÓN (persona.contrasena, sin hash)
-- =====================================================================
DROP PROCEDURE IF EXISTS sp_persona_obtener_credencial;
DROP PROCEDURE IF EXISTS sp_persona_obtener_credencial_por_id;
DROP PROCEDURE IF EXISTS sp_persona_actualizar_contrasena;

DELIMITER $$
-- Busca a la persona por DNI o por correo y devuelve sus datos + contraseña.
-- Si coincide por DNI tiene prioridad sobre una coincidencia por correo.
CREATE PROCEDURE sp_persona_obtener_credencial(
    IN p_usuario VARCHAR(150)
)
BEGIN
    SELECT id, tipo_persona, dni, nombres, apellidos, correo, contrasena
    FROM persona
    WHERE dni = p_usuario
       OR (p_usuario <> '' AND correo = p_usuario)
    ORDER BY (dni = p_usuario) DESC
    LIMIT 1;
END$$
DELIMITER ;

DELIMITER $$
-- Misma información, pero por ID (para cambiar contraseña verificando la actual).
CREATE PROCEDURE sp_persona_obtener_credencial_por_id(
    IN p_id INT
)
BEGIN
    SELECT id, tipo_persona, dni, nombres, apellidos, correo, contrasena
    FROM persona
    WHERE id = p_id;
END$$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE sp_persona_actualizar_contrasena(
    IN p_id          INT,
    IN p_contrasena  VARCHAR(100)
)
BEGIN
    UPDATE persona
    SET contrasena = p_contrasena
    WHERE id = p_id;
END$$
DELIMITER ;

-- #####################################################################
-- ##  03_datos_prueba.sql
-- #####################################################################
-- =====================================================================
--  03_datos_prueba.sql  —  Datos de prueba para TODO el sistema
--  Ejecutar DESPUÉS de 01_tablas.sql y 02_procedures.sql, UNA sola vez
--  (si lo repites, lo ya insertado se ignora, pero triajes/atenciones se duplicarían).
--
--  Todas las cuentas: usuario = DNI  y  contraseña = DNI.
--    Administradores   44010101 (Ana)        44010102 (Roberto, secretaria)
--    Médicos generales 42010101 / 42010102 / 42010103
--    Especialistas     43010101 ... 43010106
--    Enfermería        45010101 ... 45010104
--    Pacientes         40112233 ... 40112244  (12)
--  Las fechas son relativas a HOY (CURDATE) para que siempre haya horarios futuros.
-- =====================================================================
USE vizzval;

-- ---------------------------------------------------------------------
-- 1) Cuentas oficiales de la clínica (las ve el paciente al pagar)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO info_pago_clinica (metodo_pago, titular, numero_o_cuenta, banco, instrucciones, politica_devolucion, activo) VALUES
('YAPE','Centro Médico Vizvall S.A.C.','987654321',NULL,'Yapea el monto exacto de tu cita al número indicado y registra el código de operación de 6 dígitos.','Devolución en 48 a 72 horas hábiles luego de la verificación administrativa.',TRUE),
('PLIN','Centro Médico Vizvall S.A.C.','987654321',NULL,'Plinea el monto exacto de tu cita al número indicado y registra el código de operación de 6 dígitos.','Devolución en 48 a 72 horas hábiles luego de la verificación administrativa.',TRUE),
('TRANSFERENCIA','Centro Médico Vizvall S.A.C.','Cta. Cte. 191-98765432-0-12 | CCI 00219100987654320124','BCP','Transfiere el monto exacto de tu cita y registra el número de operación.','Devolución en 48 a 72 horas hábiles luego de la verificación administrativa.',TRUE);

-- ---------------------------------------------------------------------
-- 2) Personal administrativo
-- ---------------------------------------------------------------------
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PERSONAL_ADMINISTRATIVO','44010101','Ana','Quispe Huamán','999000001','admin@vizvall.pe','44010101','1985-03-10');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ADM-001',3500,'2024-01-02' FROM persona WHERE dni='44010101';
INSERT IGNORE INTO personal_administrativo (id,cargo,bonificacion_gestion) SELECT id,'ADMINISTRADOR',0.00 FROM persona WHERE dni='44010101';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PERSONAL_ADMINISTRATIVO','44010102','Roberto','Díaz Palomino','999000011','secretaria@vizvall.pe','44010102','1990-06-22');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ADM-002',2200,'2024-01-02' FROM persona WHERE dni='44010102';
INSERT IGNORE INTO personal_administrativo (id,cargo,bonificacion_gestion) SELECT id,'SECRETARIA',0.00 FROM persona WHERE dni='44010102';

-- ---------------------------------------------------------------------
-- 3) Médicos generales
-- ---------------------------------------------------------------------
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_GENERAL','42010101','Carlos','Mendoza Ríos','999000003','carlos.mendoza@vizvall.pe','42010101','1980-11-05');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-MED-001',5000,'2024-01-02' FROM persona WHERE dni='42010101';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-10001','MEDICINA_GENERAL' FROM persona WHERE dni='42010101';
INSERT IGNORE INTO medico_general (id,bono_por_ecografia,cantidad_ecografias_mes) SELECT id,15.00,0 FROM persona WHERE dni='42010101';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_GENERAL','42010102','Lucía','Paredes Soto','999000013','lucia.paredes@vizvall.pe','42010102','1984-02-17');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-MED-002',5000,'2024-01-02' FROM persona WHERE dni='42010102';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-10002','MEDICINA_GENERAL' FROM persona WHERE dni='42010102';
INSERT IGNORE INTO medico_general (id,bono_por_ecografia,cantidad_ecografias_mes) SELECT id,15.00,0 FROM persona WHERE dni='42010102';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_GENERAL','42010103','Jorge','Salazar Cruz','999000023','jorge.salazar@vizvall.pe','42010103','1978-09-30');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-MED-003',5200,'2024-01-02' FROM persona WHERE dni='42010103';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-10003','MEDICINA_GENERAL' FROM persona WHERE dni='42010103';
INSERT IGNORE INTO medico_general (id,bono_por_ecografia,cantidad_ecografias_mes) SELECT id,15.00,0 FROM persona WHERE dni='42010103';

-- ---------------------------------------------------------------------
-- 4) Médicos especialistas
-- ---------------------------------------------------------------------
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_ESPECIALISTA','43010101','Patricia','Rojas Vela','999000031','patricia.rojas@vizvall.pe','43010101','1979-04-12');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ESP-001',4000,'2024-01-02' FROM persona WHERE dni='43010101';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-20001','GINECOLOGIA' FROM persona WHERE dni='43010101';
INSERT IGNORE INTO medico_especialista (id,es_freelance,porcentaje_honorario,honorarios_acumulados_mes) SELECT id,FALSE,0.6,0.00 FROM persona WHERE dni='43010101';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_ESPECIALISTA','43010102','Miguel','Torres León','999000032','miguel.torres@vizvall.pe','43010102','1975-08-03');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ESP-002',4000,'2024-01-02' FROM persona WHERE dni='43010102';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-20002','TRAUMATOLOGIA' FROM persona WHERE dni='43010102';
INSERT IGNORE INTO medico_especialista (id,es_freelance,porcentaje_honorario,honorarios_acumulados_mes) SELECT id,FALSE,0.55,0.00 FROM persona WHERE dni='43010102';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_ESPECIALISTA','43010103','Elena','Vargas Ibáñez','999000033','elena.vargas@vizvall.pe','43010103','1982-12-19');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ESP-003',0,'2024-01-02' FROM persona WHERE dni='43010103';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-20003','OFTALMOLOGIA' FROM persona WHERE dni='43010103';
INSERT IGNORE INTO medico_especialista (id,es_freelance,porcentaje_honorario,honorarios_acumulados_mes) SELECT id,TRUE,0.6,0.00 FROM persona WHERE dni='43010103';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_ESPECIALISTA','43010104','Ricardo','Luna Fuentes','999000034','ricardo.luna@vizvall.pe','43010104','1972-01-25');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ESP-004',4000,'2024-01-02' FROM persona WHERE dni='43010104';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-20004','CIRUGIA_CARDIOVASCULAR' FROM persona WHERE dni='43010104';
INSERT IGNORE INTO medico_especialista (id,es_freelance,porcentaje_honorario,honorarios_acumulados_mes) SELECT id,FALSE,0.7,0.00 FROM persona WHERE dni='43010104';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_ESPECIALISTA','43010105','Sofía','Ramos Chávez','999000035','sofia.ramos@vizvall.pe','43010105','1988-05-08');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ESP-005',0,'2024-01-02' FROM persona WHERE dni='43010105';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-20005','NUTRICION' FROM persona WHERE dni='43010105';
INSERT IGNORE INTO medico_especialista (id,es_freelance,porcentaje_honorario,honorarios_acumulados_mes) SELECT id,TRUE,0.5,0.00 FROM persona WHERE dni='43010105';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('MEDICO_ESPECIALISTA','43010106','Andrés','Castillo Mora','999000036','andres.castillo@vizvall.pe','43010106','1981-10-14');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ESP-006',4000,'2024-01-02' FROM persona WHERE dni='43010106';
INSERT IGNORE INTO medico (id,cmp,especialidad) SELECT id,'CMP-20006','UROLOGIA' FROM persona WHERE dni='43010106';
INSERT IGNORE INTO medico_especialista (id,es_freelance,porcentaje_honorario,honorarios_acumulados_mes) SELECT id,FALSE,0.6,0.00 FROM persona WHERE dni='43010106';

-- ---------------------------------------------------------------------
-- 5) Personal de enfermería
-- ---------------------------------------------------------------------
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PERSONAL_ENFERMERIA','45010101','María','Gonzales Peña','999000041','maria.gonzales@vizvall.pe','45010101','1990-02-14');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ENF-001',2500,'2024-01-02' FROM persona WHERE dni='45010101';
INSERT IGNORE INTO personal_enfermeria (id,colegiatura_cep,turno_asignado) SELECT id,'CEP-30001','Mañana' FROM persona WHERE dni='45010101';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PERSONAL_ENFERMERIA','45010102','Rosa','Medina Alva','999000042','rosa.medina@vizvall.pe','45010102','1992-07-09');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ENF-002',2500,'2024-01-02' FROM persona WHERE dni='45010102';
INSERT IGNORE INTO personal_enfermeria (id,colegiatura_cep,turno_asignado) SELECT id,'CEP-30002','Tarde' FROM persona WHERE dni='45010102';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PERSONAL_ENFERMERIA','45010103','Carmen','Ortega Lazo','999000043','carmen.ortega@vizvall.pe','45010103','1989-11-27');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ENF-003',2500,'2024-01-02' FROM persona WHERE dni='45010103';
INSERT IGNORE INTO personal_enfermeria (id,colegiatura_cep,turno_asignado) SELECT id,'CEP-30003','Mañana' FROM persona WHERE dni='45010103';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PERSONAL_ENFERMERIA','45010104','Diana','Flores Ccori','999000044','diana.flores@vizvall.pe','45010104','1994-03-03');
INSERT IGNORE INTO empleado (id,codigo_empleado,sueldo_base,fecha_ingreso) SELECT id,'EMP-ENF-004',2500,'2024-01-02' FROM persona WHERE dni='45010104';
INSERT IGNORE INTO personal_enfermeria (id,colegiatura_cep,turno_asignado) SELECT id,'CEP-30004','Noche' FROM persona WHERE dni='45010104';

-- ---------------------------------------------------------------------
-- 6) Pacientes (con su historia clínica)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112233','Luis','Ramírez Soto','999100001','luis.ramirez@correo.com','40112233','1992-07-21');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Madre - 999200001' FROM persona WHERE dni='40112233';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 30 DAY),'NINGUNO' FROM persona WHERE dni='40112233';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112234','Valeria','Campos Rivas','999100002','valeria.campos@correo.com','40112234','1998-01-15');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Padre - 999200002' FROM persona WHERE dni='40112234';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 37 DAY),'PATOLOGICO' FROM persona WHERE dni='40112234';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112235','Diego','Herrera Pinto','999100003','diego.herrera@correo.com','40112235','1985-05-30');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Esposa - 999200003' FROM persona WHERE dni='40112235';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 44 DAY),'NO_PATOLOGICO' FROM persona WHERE dni='40112235';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112236','Camila','Navarro Silva','999100004','camila.navarro@correo.com','40112236','2001-09-09');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Madre - 999200004' FROM persona WHERE dni='40112236';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 51 DAY),'MEDICAMENTOS' FROM persona WHERE dni='40112236';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112237','Jesús','Alarcón Vega','999100005','jesus.alarcon@correo.com','40112237','1970-12-01');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Hijo - 999200005' FROM persona WHERE dni='40112237';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 58 DAY),'NINGUNO' FROM persona WHERE dni='40112237';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112238','Fiorella','Paz Delgado','999100006','fiorella.paz@correo.com','40112238','1995-04-18');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Hermana - 999200006' FROM persona WHERE dni='40112238';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 65 DAY),'PATOLOGICO' FROM persona WHERE dni='40112238';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112239','Marco','Zevallos Tello','999100007','marco.zevallos@correo.com','40112239','1988-08-25');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Esposa - 999200007' FROM persona WHERE dni='40112239';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 72 DAY),'NO_PATOLOGICO' FROM persona WHERE dni='40112239';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112240','Daniela','Cárdenas Ruiz','999100008','daniela.cardenas@correo.com','40112240','1999-11-11');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Madre - 999200008' FROM persona WHERE dni='40112240';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 79 DAY),'MEDICAMENTOS' FROM persona WHERE dni='40112240';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112241','Sergio','Bustamante Ochoa','999100009','sergio.bustamante@correo.com','40112241','1965-02-28');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Esposa - 999200009' FROM persona WHERE dni='40112241';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 86 DAY),'NINGUNO' FROM persona WHERE dni='40112241';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112242','Isabel','Montoya Reyes','999100010','isabel.montoya@correo.com','40112242','1990-06-06');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Esposo - 999200010' FROM persona WHERE dni='40112242';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 93 DAY),'PATOLOGICO' FROM persona WHERE dni='40112242';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112243','Hugo','Peralta Cano','999100011','hugo.peralta@correo.com','40112243','2003-03-20');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Padre - 999200011' FROM persona WHERE dni='40112243';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 100 DAY),'NO_PATOLOGICO' FROM persona WHERE dni='40112243';
INSERT IGNORE INTO persona (tipo_persona,dni,nombres,apellidos,telefono,correo,contrasena,fecha_nacimiento) VALUES ('PACIENTE','40112244','Natalia','Aguirre Lima','999100012','natalia.aguirre@correo.com','40112244','1983-10-02');
INSERT IGNORE INTO paciente (id,contacto_emergencia) SELECT id,'Hermano - 999200012' FROM persona WHERE dni='40112244';
INSERT IGNORE INTO historia_clinica (paciente_id,fecha_apertura,antecedente_medico) SELECT id,DATE_SUB(NOW(),INTERVAL 107 DAY),'MEDICAMENTOS' FROM persona WHERE dni='40112244';

-- ---------------------------------------------------------------------
-- 7) Servicios médicos (consultas, laboratorio, cardiovascular, ecografías)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-MG-01','Consulta Medicina General - Dr. Mendoza',80);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'MEDICINA_GENERAL',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-MG-01' AND p.dni='42010101';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-MG-02','Consulta Medicina General - Dra. Paredes',80);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'MEDICINA_GENERAL',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-MG-02' AND p.dni='42010102';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-MG-03','Consulta Medicina General - Dr. Salazar',85);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'MEDICINA_GENERAL',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-MG-03' AND p.dni='42010103';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-GIN','Consulta Ginecología',150);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'GINECOLOGIA',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-GIN' AND p.dni='43010101';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-TRA','Consulta Traumatología',160);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'TRAUMATOLOGIA',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-TRA' AND p.dni='43010102';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-OFT','Consulta Oftalmología',140);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'OFTALMOLOGIA',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-OFT' AND p.dni='43010103';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-CAR','Consulta Cirugía Cardiovascular',200);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'CIRUGIA_CARDIOVASCULAR',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-CAR' AND p.dni='43010104';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-NUT','Consulta Nutrición',110);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'NUTRICION',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-NUT' AND p.dni='43010105';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('CONSULTA_MEDICA','CNS-URO','Consulta Urología',150);
INSERT IGNORE INTO consulta_medica (id,especialidad,medico_asignado_id,porcentaje_retencion_centro) SELECT s.id,'UROLOGIA',p.id,0.3000 FROM servicio_medico s, persona p WHERE s.codigo='CNS-URO' AND p.dni='43010106';
INSERT IGNORE INTO laboratorio_externo (ruc,razon_social,direccion,telefono,es_proveedor_exclusivo) VALUES ('20511122233','Laboratorios Andinos S.A.C.','Av. Javier Prado Este 1234, San Borja','014445566',TRUE),('20544455566','Análisis Clínicos Lima S.A.C.','Av. Arequipa 2020, Lince','014447788',FALSE);
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('EXAMEN_LABORATORIO','LAB-HEM','Hemograma completo',35);
INSERT IGNORE INTO examen_laboratorio (id,indicaciones_preparacion,laboratorio_convenio_id) SELECT s.id,'Ayuno de 8 horas',l.id FROM servicio_medico s, laboratorio_externo l WHERE s.codigo='LAB-HEM' AND l.ruc='20511122233';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('EXAMEN_LABORATORIO','LAB-GLU','Glucosa en ayunas',20);
INSERT IGNORE INTO examen_laboratorio (id,indicaciones_preparacion,laboratorio_convenio_id) SELECT s.id,'Ayuno de 8 a 12 horas',l.id FROM servicio_medico s, laboratorio_externo l WHERE s.codigo='LAB-GLU' AND l.ruc='20511122233';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('EXAMEN_LABORATORIO','LAB-PER','Perfil lipídico',55);
INSERT IGNORE INTO examen_laboratorio (id,indicaciones_preparacion,laboratorio_convenio_id) SELECT s.id,'Ayuno de 12 horas',l.id FROM servicio_medico s, laboratorio_externo l WHERE s.codigo='LAB-PER' AND l.ruc='20511122233';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('EXAMEN_LABORATORIO','LAB-ORI','Examen completo de orina',18);
INSERT IGNORE INTO examen_laboratorio (id,indicaciones_preparacion,laboratorio_convenio_id) SELECT s.id,'Primera orina de la mañana',l.id FROM servicio_medico s, laboratorio_externo l WHERE s.codigo='LAB-ORI' AND l.ruc='20544455566';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('EXAMEN_LABORATORIO','LAB-TSH','Hormona TSH',60);
INSERT IGNORE INTO examen_laboratorio (id,indicaciones_preparacion,laboratorio_convenio_id) SELECT s.id,'Sin indicaciones especiales',l.id FROM servicio_medico s, laboratorio_externo l WHERE s.codigo='LAB-TSH' AND l.ruc='20544455566';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('EXAMEN_LABORATORIO','LAB-COV','Prueba rápida antígeno',45);
INSERT IGNORE INTO examen_laboratorio (id,indicaciones_preparacion,laboratorio_convenio_id) SELECT s.id,'Sin indicaciones especiales',l.id FROM servicio_medico s, laboratorio_externo l WHERE s.codigo='LAB-COV' AND l.ruc='20544455566';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('PROCEDIMIENTO_CARDIOVASCULAR','CAR-ELE','Electrocardiograma con evaluación',120);
INSERT IGNORE INTO procedimiento_cardiovascular (id,tipo_curacion,costo_insumos_especiales,honorario_cirujano,cirujano_responsable_id) SELECT s.id,'Electrocardiograma de reposo',10,80,p.id FROM servicio_medico s, persona p WHERE s.codigo='CAR-ELE' AND p.dni='43010104';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('PROCEDIMIENTO_CARDIOVASCULAR','CAR-HOL','Monitoreo Holter 24 horas',280);
INSERT IGNORE INTO procedimiento_cardiovascular (id,tipo_curacion,costo_insumos_especiales,honorario_cirujano,cirujano_responsable_id) SELECT s.id,'Holter de ritmo cardíaco',40,150,p.id FROM servicio_medico s, persona p WHERE s.codigo='CAR-HOL' AND p.dni='43010104';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('PROCEDIMIENTO_CARDIOVASCULAR','CAR-ECO','Ecocardiograma Doppler',350);
INSERT IGNORE INTO procedimiento_cardiovascular (id,tipo_curacion,costo_insumos_especiales,honorario_cirujano,cirujano_responsable_id) SELECT s.id,'Ecocardiografía transtorácica',30,200,p.id FROM servicio_medico s, persona p WHERE s.codigo='CAR-ECO' AND p.dni='43010104';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('ECOGRAFIA','ECO-ABD','Ecografía abdominal',100);
INSERT IGNORE INTO procedimiento_ecografia (id,region_anatomica,costo_insumos_ecografo,bonificacion_medico,medico_operador_id) SELECT s.id,'Abdominal',12,20,p.id FROM servicio_medico s, persona p WHERE s.codigo='ECO-ABD' AND p.dni='42010101';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('ECOGRAFIA','ECO-PEL','Ecografía pélvica',110);
INSERT IGNORE INTO procedimiento_ecografia (id,region_anatomica,costo_insumos_ecografo,bonificacion_medico,medico_operador_id) SELECT s.id,'Pélvica',12,20,p.id FROM servicio_medico s, persona p WHERE s.codigo='ECO-PEL' AND p.dni='42010102';
INSERT IGNORE INTO servicio_medico (tipo_servicio,codigo,nombre,precio_base) VALUES ('ECOGRAFIA','ECO-TIR','Ecografía tiroidea',95);
INSERT IGNORE INTO procedimiento_ecografia (id,region_anatomica,costo_insumos_ecografo,bonificacion_medico,medico_operador_id) SELECT s.id,'Tiroidea',10,18,p.id FROM servicio_medico s, persona p WHERE s.codigo='ECO-TIR' AND p.dni='42010103';

-- ---------------------------------------------------------------------
-- 8) Horarios libres: cada médico, de HOY+2 a HOY+8, 8 bloques de 30 min por día
-- ---------------------------------------------------------------------
INSERT INTO horario_disponibilidad (medico_id,fecha,hora_inicio,hora_fin,esta_reservado)
SELECT p.id, DATE_ADD(CURDATE(), INTERVAL d.n DAY), s.ini, ADDTIME(s.ini,'00:30:00'), FALSE
FROM persona p
JOIN (SELECT 2 n UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8) d
JOIN (SELECT '09:00:00' ini UNION ALL SELECT '09:30:00' UNION ALL SELECT '10:00:00' UNION ALL SELECT '10:30:00'
      UNION ALL SELECT '15:00:00' UNION ALL SELECT '15:30:00' UNION ALL SELECT '16:00:00' UNION ALL SELECT '16:30:00') s
WHERE p.tipo_persona IN ('MEDICO_GENERAL','MEDICO_ESPECIALISTA')
  AND NOT EXISTS (SELECT 1 FROM horario_disponibilidad h
                  WHERE h.medico_id=p.id AND h.fecha=DATE_ADD(CURDATE(), INTERVAL d.n DAY) AND h.hora_inicio=s.ini);

-- ---------------------------------------------------------------------
-- 9) Citas y pagos en TODOS los estados (para probar la validación del administrador)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2001',80,0,0.00,'YAPE','PENDIENTE',NULL,NULL,NULL,'NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2001',(SELECT id FROM persona WHERE dni='40112233'),(SELECT id FROM persona WHERE dni='42010101'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-01'),DATE_ADD(CURDATE(),INTERVAL 2 DAY),'09:00:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2001'),'Esperando pago del paciente';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='42010101') AND fecha=DATE_ADD(CURDATE(),INTERVAL 2 DAY) AND hora_inicio='09:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2002',80,80,0.00,'YAPE','EN_VERIFICACION','482910',SHA2('voucher-C-2002',256),'https://vizvall.example/comprobantes/C-2002.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2002',(SELECT id FROM persona WHERE dni='40112234'),(SELECT id FROM persona WHERE dni='42010102'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-02'),DATE_ADD(CURDATE(),INTERVAL 2 DAY),'09:30:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2002'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='42010102') AND fecha=DATE_ADD(CURDATE(),INTERVAL 2 DAY) AND hora_inicio='09:30:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2003',150,150,0.00,'PLIN','EN_VERIFICACION','771203',SHA2('voucher-C-2003',256),'https://vizvall.example/comprobantes/C-2003.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2003',(SELECT id FROM persona WHERE dni='40112235'),(SELECT id FROM persona WHERE dni='43010101'),(SELECT id FROM servicio_medico WHERE codigo='CNS-GIN'),DATE_ADD(CURDATE(),INTERVAL 3 DAY),'10:00:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2003'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010101') AND fecha=DATE_ADD(CURDATE(),INTERVAL 3 DAY) AND hora_inicio='10:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2004',160,160,0.00,'TRANSFERENCIA','EN_VERIFICACION','00918273',SHA2('voucher-C-2004',256),'https://vizvall.example/comprobantes/C-2004.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2004',(SELECT id FROM persona WHERE dni='40112236'),(SELECT id FROM persona WHERE dni='43010102'),(SELECT id FROM servicio_medico WHERE codigo='CNS-TRA'),DATE_ADD(CURDATE(),INTERVAL 3 DAY),'10:30:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2004'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010102') AND fecha=DATE_ADD(CURDATE(),INTERVAL 3 DAY) AND hora_inicio='10:30:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2005',140,70,0.00,'YAPE','EN_VERIFICACION','553018',SHA2('voucher-C-2005',256),'https://vizvall.example/comprobantes/C-2005.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2005',(SELECT id FROM persona WHERE dni='40112237'),(SELECT id FROM persona WHERE dni='43010103'),(SELECT id FROM servicio_medico WHERE codigo='CNS-OFT'),DATE_ADD(CURDATE(),INTERVAL 4 DAY),'15:00:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2005'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010103') AND fecha=DATE_ADD(CURDATE(),INTERVAL 4 DAY) AND hora_inicio='15:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2006',85,95,0.00,'PLIN','EN_VERIFICACION','339471',SHA2('voucher-C-2006',256),'https://vizvall.example/comprobantes/C-2006.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2006',(SELECT id FROM persona WHERE dni='40112238'),(SELECT id FROM persona WHERE dni='42010103'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-03'),DATE_ADD(CURDATE(),INTERVAL 4 DAY),'15:30:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2006'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='42010103') AND fecha=DATE_ADD(CURDATE(),INTERVAL 4 DAY) AND hora_inicio='15:30:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2007',110,110,0.00,'YAPE','EN_VERIFICACION','612845',SHA2('voucher-C-2007',256),'https://vizvall.example/comprobantes/C-2007.jpg','RESERVA_VENCIDA_CON_PAGO',NOW(),DATE_SUB(NOW(),INTERVAL 3 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2007',(SELECT id FROM persona WHERE dni='40112239'),(SELECT id FROM persona WHERE dni='43010105'),(SELECT id FROM servicio_medico WHERE codigo='CNS-NUT'),DATE_ADD(CURDATE(),INTERVAL 5 DAY),'16:00:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2007'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010105') AND fecha=DATE_ADD(CURDATE(),INTERVAL 5 DAY) AND hora_inicio='16:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2008',80,80,0.00,'YAPE','PAGADO_TOTAL','190284',SHA2('voucher-C-2008',256),'https://vizvall.example/comprobantes/C-2008.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL 0 DAY),'Operación verificada en banca BCP',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2008',(SELECT id FROM persona WHERE dni='40112240'),(SELECT id FROM persona WHERE dni='42010101'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-01'),DATE_ADD(CURDATE(),INTERVAL 5 DAY),'09:00:00','CONFIRMADA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2008'),'Pago verificado y confirmado por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='42010101') AND fecha=DATE_ADD(CURDATE(),INTERVAL 5 DAY) AND hora_inicio='09:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2009',200,200,0.00,'TRANSFERENCIA','PAGADO_TOTAL','00455621',SHA2('voucher-C-2009',256),'https://vizvall.example/comprobantes/C-2009.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL 0 DAY),'Transferencia confirmada',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2009',(SELECT id FROM persona WHERE dni='40112241'),(SELECT id FROM persona WHERE dni='43010104'),(SELECT id FROM servicio_medico WHERE codigo='CNS-CAR'),DATE_ADD(CURDATE(),INTERVAL 6 DAY),'09:30:00','CONFIRMADA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2009'),'Pago verificado y confirmado por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010104') AND fecha=DATE_ADD(CURDATE(),INTERVAL 6 DAY) AND hora_inicio='09:30:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2010',150,75,0.00,'PLIN','ADELANTO_PAGADO','847362',SHA2('voucher-C-2010',256),'https://vizvall.example/comprobantes/C-2010.jpg','NINGUNO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),(SELECT id FROM persona WHERE dni='44010102'),DATE_ADD(NOW(),INTERVAL 0 DAY),'Adelanto del 50% verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2010',(SELECT id FROM persona WHERE dni='40112242'),(SELECT id FROM persona WHERE dni='43010106'),(SELECT id FROM servicio_medico WHERE codigo='CNS-URO'),DATE_ADD(CURDATE(),INTERVAL 6 DAY),'10:00:00','CONFIRMADA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2010'),'Pago verificado y confirmado por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010106') AND fecha=DATE_ADD(CURDATE(),INTERVAL 6 DAY) AND hora_inicio='10:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2011',80,80,0.00,'YAPE','RECHAZADO','999111',SHA2('voucher-C-2011',256),'https://vizvall.example/comprobantes/C-2011.jpg','PAGO_NO_CONFIRMADO',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL 0 DAY),'Código de operación no figura en el banco',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2011',(SELECT id FROM persona WHERE dni='40112243'),(SELECT id FROM persona WHERE dni='42010102'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-02'),DATE_ADD(CURDATE(),INTERVAL 7 DAY),'15:00:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2011'),'Pago rechazado: el código de operación no figura en el banco';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='42010102') AND fecha=DATE_ADD(CURDATE(),INTERVAL 7 DAY) AND hora_inicio='15:00:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2012',150,150,0.00,'PLIN','POR_REEMBOLSAR','265094',SHA2('voucher-C-2012',256),'https://vizvall.example/comprobantes/C-2012.jpg','DEVOLUCION_PENDIENTE',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL 0 DAY),'Paciente solicitó anular la cita',150,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2012',(SELECT id FROM persona WHERE dni='40112244'),(SELECT id FROM persona WHERE dni='43010101'),(SELECT id FROM servicio_medico WHERE codigo='CNS-GIN'),DATE_ADD(CURDATE(),INTERVAL 7 DAY),'15:30:00','CANCELADA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2012'),'Cita cancelada: pago por reembolsar';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2013',160,160,0.00,'TRANSFERENCIA','REEMBOLSADO','00776655',SHA2('voucher-C-2013',256),'https://vizvall.example/comprobantes/C-2013.jpg','DEVOLUCION_PENDIENTE',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL 0 DAY),'Reembolso realizado por transferencia',160,NOW());
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2013',(SELECT id FROM persona WHERE dni='40112233'),(SELECT id FROM persona WHERE dni='43010102'),(SELECT id FROM servicio_medico WHERE codigo='CNS-TRA'),DATE_ADD(CURDATE(),INTERVAL 8 DAY),'16:00:00','CANCELADA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2013'),'Cita cancelada: pago reembolsado';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-2014',110,110,0.00,'TRANSFERENCIA','EN_VERIFICACION','00112233',SHA2('voucher-C-2014',256),'https://vizvall.example/comprobantes/C-2014.jpg','OPERACION_DUPLICADA',NOW(),DATE_ADD(NOW(),INTERVAL 2 HOUR),NULL,NULL,NULL,0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-2014',(SELECT id FROM persona WHERE dni='40112234'),(SELECT id FROM persona WHERE dni='43010105'),(SELECT id FROM servicio_medico WHERE codigo='CNS-NUT'),DATE_ADD(CURDATE(),INTERVAL 8 DAY),'16:30:00','PENDIENTE',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-2014'),'En verificación de pago por administración';

UPDATE horario_disponibilidad SET esta_reservado=TRUE WHERE medico_id=(SELECT id FROM persona WHERE dni='43010105') AND fecha=DATE_ADD(CURDATE(),INTERVAL 8 DAY) AND hora_inicio='16:30:00';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-1001',80,80,0.00,'YAPE','PAGADO_TOTAL','100001',SHA2('voucher-C-1001',256),'https://vizvall.example/comprobantes/C-1001.jpg','NINGUNO',DATE_ADD(NOW(),INTERVAL -21 DAY),NULL,(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL -20 DAY),'Verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-1001',(SELECT id FROM persona WHERE dni='40112233'),(SELECT id FROM persona WHERE dni='42010101'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-01'),DATE_ADD(CURDATE(),INTERVAL -20 DAY),'09:00:00','ATENDIDA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-1001'),'Atendida';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-1002',150,150,0.00,'PLIN','PAGADO_TOTAL','100002',SHA2('voucher-C-1002',256),'https://vizvall.example/comprobantes/C-1002.jpg','NINGUNO',DATE_ADD(NOW(),INTERVAL -16 DAY),NULL,(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL -15 DAY),'Verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-1002',(SELECT id FROM persona WHERE dni='40112235'),(SELECT id FROM persona WHERE dni='43010101'),(SELECT id FROM servicio_medico WHERE codigo='CNS-GIN'),DATE_ADD(CURDATE(),INTERVAL -15 DAY),'10:00:00','ATENDIDA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-1002'),'Atendida';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-1003',160,160,0.00,'TRANSFERENCIA','PAGADO_TOTAL','00100003',SHA2('voucher-C-1003',256),'https://vizvall.example/comprobantes/C-1003.jpg','NINGUNO',DATE_ADD(NOW(),INTERVAL -11 DAY),NULL,(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL -10 DAY),'Verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-1003',(SELECT id FROM persona WHERE dni='40112237'),(SELECT id FROM persona WHERE dni='43010102'),(SELECT id FROM servicio_medico WHERE codigo='CNS-TRA'),DATE_ADD(CURDATE(),INTERVAL -10 DAY),'15:00:00','ATENDIDA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-1003'),'Atendida';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-1004',80,80,0.00,'YAPE','PAGADO_TOTAL','100004',SHA2('voucher-C-1004',256),'https://vizvall.example/comprobantes/C-1004.jpg','NINGUNO',DATE_ADD(NOW(),INTERVAL -7 DAY),NULL,(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL -6 DAY),'Verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-1004',(SELECT id FROM persona WHERE dni='40112238'),(SELECT id FROM persona WHERE dni='42010102'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-02'),DATE_ADD(CURDATE(),INTERVAL -6 DAY),'09:30:00','ATENDIDA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-1004'),'Atendida';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-1005',200,200,0.00,'TRANSFERENCIA','PAGADO_TOTAL','00100005',SHA2('voucher-C-1005',256),'https://vizvall.example/comprobantes/C-1005.jpg','NINGUNO',DATE_ADD(NOW(),INTERVAL -4 DAY),NULL,(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL -3 DAY),'Verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-1005',(SELECT id FROM persona WHERE dni='40112241'),(SELECT id FROM persona WHERE dni='43010104'),(SELECT id FROM servicio_medico WHERE codigo='CNS-CAR'),DATE_ADD(CURDATE(),INTERVAL -3 DAY),'16:00:00','ATENDIDA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-1005'),'Atendida';

INSERT IGNORE INTO pago (codigo_transaccion,monto_total,monto_reserva,monto_descuento,metodo_pago,estado_pago,referencia_operacion,comprobante_hash,comprobante_url,razon_caso,fecha_pago,fecha_limite_verificacion,admin_revisor_id,fecha_revision,nota_revision,monto_reembolsado,fecha_reembolso)
VALUES ('TX-C-1006',85,85,0.00,'PLIN','PAGADO_TOTAL','100006',SHA2('voucher-C-1006',256),'https://vizvall.example/comprobantes/C-1006.jpg','NINGUNO',DATE_ADD(NOW(),INTERVAL -3 DAY),NULL,(SELECT id FROM persona WHERE dni='44010101'),DATE_ADD(NOW(),INTERVAL -2 DAY),'Verificado',0,NULL);
INSERT IGNORE INTO cita_medica (codigo_cita,paciente_id,medico_id,servicio_medico_id,fecha_cita,hora_cita,estado_cita,pago_id,observaciones)
SELECT 'C-1006',(SELECT id FROM persona WHERE dni='40112242'),(SELECT id FROM persona WHERE dni='42010103'),(SELECT id FROM servicio_medico WHERE codigo='CNS-MG-03'),DATE_ADD(CURDATE(),INTERVAL -2 DAY),'10:30:00','ATENDIDA',(SELECT id FROM pago WHERE codigo_transaccion='TX-C-1006'),'Atendida';

-- ---------------------------------------------------------------------
-- 10) Catálogos clínicos: diagnósticos CIE-10 y medicamentos
-- ---------------------------------------------------------------------
INSERT IGNORE INTO diagnostico_cie10 (codigo,descripcion,categoria) VALUES
('J00','Rinofaringitis aguda (resfriado común)','Respiratorio'),
('J06.9','Infección aguda de las vías respiratorias superiores','Respiratorio'),
('I10','Hipertensión esencial (primaria)','Cardiovascular'),
('E11.9','Diabetes mellitus tipo 2 sin complicaciones','Endocrino'),
('K29.7','Gastritis no especificada','Digestivo'),
('M54.5','Lumbalgia','Musculoesquelético'),
('N76.0','Vaginitis aguda','Ginecológico'),
('H10.9','Conjuntivitis no especificada','Oftalmológico'),
('R51','Cefalea','Síntomas generales'),
('E66.9','Obesidad no especificada','Nutricional');
INSERT INTO medicamento (nombre_medicamento,presentacion,concentracion)
SELECT t.n,t.p,t.c FROM (
SELECT 'Paracetamol' n,'Tableta' p,'500mg' c
UNION ALL SELECT 'Ibuprofeno' n,'Tableta' p,'400mg' c
UNION ALL SELECT 'Amoxicilina' n,'Cápsula' p,'500mg' c
UNION ALL SELECT 'Omeprazol' n,'Cápsula' p,'20mg' c
UNION ALL SELECT 'Loratadina' n,'Tableta' p,'10mg' c
UNION ALL SELECT 'Diclofenaco' n,'Ampolla' p,'75mg' c
UNION ALL SELECT 'Metformina' n,'Tableta' p,'850mg' c
UNION ALL SELECT 'Losartán' n,'Tableta' p,'50mg' c
UNION ALL SELECT 'Azitromicina' n,'Tableta' p,'500mg' c
UNION ALL SELECT 'Salbutamol' n,'Inhalador' p,'100mcg' c
) t WHERE NOT EXISTS (SELECT 1 FROM medicamento m WHERE m.nombre_medicamento=t.n AND m.concentracion=t.c);

-- ---------------------------------------------------------------------
-- 11) Triajes, atenciones, diagnósticos y recetas de las citas ya ATENDIDAS
-- ---------------------------------------------------------------------
INSERT INTO triaje (peso_kg,talla_metros,presion_arterial,temperatura_celsius,frecuencia_cardiaca_lpm,fecha_hora,enfermero_id) SELECT 70.5,1.72,'120/80',36.6,76,DATE_ADD(NOW(),INTERVAL -20 DAY),id FROM persona WHERE dni='45010101';
SET @tri=LAST_INSERT_ID();
INSERT INTO atencion_medica (cita_asociada_id,triaje_id,historia_clinica_id,analisis,indicaciones,fecha_hora,completada)
SELECT c.id,@tri,h.id,'Dolor de garganta y tos hace 3 días','Reposo e hidratación; control en 5 días',DATE_ADD(NOW(),INTERVAL -20 DAY),TRUE FROM cita_medica c JOIN historia_clinica h ON h.paciente_id=c.paciente_id WHERE c.codigo_cita='C-1001';
SET @aten=LAST_INSERT_ID();
INSERT INTO diagnostico_atencion (atencion_id,diagnostico_id,observaciones) SELECT @aten,id,'Diagnóstico principal' FROM diagnostico_cie10 WHERE codigo='J06.9';
INSERT INTO receta (atencion_medica_id,fecha_creacion) VALUES (@aten,DATE_ADD(NOW(),INTERVAL -20 DAY));
SET @rec=LAST_INSERT_ID();
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 tableta cada 8 horas','5 días' FROM medicamento WHERE nombre_medicamento='Paracetamol' AND concentracion='500mg';
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 tableta cada 24 horas','5 días' FROM medicamento WHERE nombre_medicamento='Loratadina' AND concentracion='10mg';

INSERT INTO triaje (peso_kg,talla_metros,presion_arterial,temperatura_celsius,frecuencia_cardiaca_lpm,fecha_hora,enfermero_id) SELECT 62.0,1.6,'110/70',36.8,82,DATE_ADD(NOW(),INTERVAL -15 DAY),id FROM persona WHERE dni='45010102';
SET @tri=LAST_INSERT_ID();
INSERT INTO atencion_medica (cita_asociada_id,triaje_id,historia_clinica_id,analisis,indicaciones,fecha_hora,completada)
SELECT c.id,@tri,h.id,'Flujo vaginal con picazón','Higiene íntima; evitar ropa ajustada',DATE_ADD(NOW(),INTERVAL -15 DAY),TRUE FROM cita_medica c JOIN historia_clinica h ON h.paciente_id=c.paciente_id WHERE c.codigo_cita='C-1002';
SET @aten=LAST_INSERT_ID();
INSERT INTO diagnostico_atencion (atencion_id,diagnostico_id,observaciones) SELECT @aten,id,'Diagnóstico principal' FROM diagnostico_cie10 WHERE codigo='N76.0';
INSERT INTO receta (atencion_medica_id,fecha_creacion) VALUES (@aten,DATE_ADD(NOW(),INTERVAL -15 DAY));
SET @rec=LAST_INSERT_ID();
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 tableta cada 24 horas','3 días' FROM medicamento WHERE nombre_medicamento='Azitromicina' AND concentracion='500mg';

INSERT INTO triaje (peso_kg,talla_metros,presion_arterial,temperatura_celsius,frecuencia_cardiaca_lpm,fecha_hora,enfermero_id) SELECT 88.0,1.75,'135/88',36.5,70,DATE_ADD(NOW(),INTERVAL -10 DAY),id FROM persona WHERE dni='45010101';
SET @tri=LAST_INSERT_ID();
INSERT INTO atencion_medica (cita_asociada_id,triaje_id,historia_clinica_id,analisis,indicaciones,fecha_hora,completada)
SELECT c.id,@tri,h.id,'Dolor lumbar tras esfuerzo','Evitar cargar peso; fisioterapia',DATE_ADD(NOW(),INTERVAL -10 DAY),TRUE FROM cita_medica c JOIN historia_clinica h ON h.paciente_id=c.paciente_id WHERE c.codigo_cita='C-1003';
SET @aten=LAST_INSERT_ID();
INSERT INTO diagnostico_atencion (atencion_id,diagnostico_id,observaciones) SELECT @aten,id,'Diagnóstico principal' FROM diagnostico_cie10 WHERE codigo='M54.5';
INSERT INTO receta (atencion_medica_id,fecha_creacion) VALUES (@aten,DATE_ADD(NOW(),INTERVAL -10 DAY));
SET @rec=LAST_INSERT_ID();
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 tableta cada 8 horas','7 días' FROM medicamento WHERE nombre_medicamento='Ibuprofeno' AND concentracion='400mg';
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 cápsula en ayunas','7 días' FROM medicamento WHERE nombre_medicamento='Omeprazol' AND concentracion='20mg';

INSERT INTO triaje (peso_kg,talla_metros,presion_arterial,temperatura_celsius,frecuencia_cardiaca_lpm,fecha_hora,enfermero_id) SELECT 58.3,1.65,'105/68',37.8,92,DATE_ADD(NOW(),INTERVAL -6 DAY),id FROM persona WHERE dni='45010103';
SET @tri=LAST_INSERT_ID();
INSERT INTO atencion_medica (cita_asociada_id,triaje_id,historia_clinica_id,analisis,indicaciones,fecha_hora,completada)
SELECT c.id,@tri,h.id,'Dolor de estómago y acidez','Dieta blanda; evitar irritantes',DATE_ADD(NOW(),INTERVAL -6 DAY),TRUE FROM cita_medica c JOIN historia_clinica h ON h.paciente_id=c.paciente_id WHERE c.codigo_cita='C-1004';
SET @aten=LAST_INSERT_ID();
INSERT INTO diagnostico_atencion (atencion_id,diagnostico_id,observaciones) SELECT @aten,id,'Diagnóstico principal' FROM diagnostico_cie10 WHERE codigo='K29.7';
INSERT INTO receta (atencion_medica_id,fecha_creacion) VALUES (@aten,DATE_ADD(NOW(),INTERVAL -6 DAY));
SET @rec=LAST_INSERT_ID();
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 cápsula en ayunas','14 días' FROM medicamento WHERE nombre_medicamento='Omeprazol' AND concentracion='20mg';

INSERT INTO triaje (peso_kg,talla_metros,presion_arterial,temperatura_celsius,frecuencia_cardiaca_lpm,fecha_hora,enfermero_id) SELECT 95.4,1.78,'145/92',36.4,68,DATE_ADD(NOW(),INTERVAL -3 DAY),id FROM persona WHERE dni='45010104';
SET @tri=LAST_INSERT_ID();
INSERT INTO atencion_medica (cita_asociada_id,triaje_id,historia_clinica_id,analisis,indicaciones,fecha_hora,completada)
SELECT c.id,@tri,h.id,'Control por presión alta','Dieta baja en sal; control mensual',DATE_ADD(NOW(),INTERVAL -3 DAY),TRUE FROM cita_medica c JOIN historia_clinica h ON h.paciente_id=c.paciente_id WHERE c.codigo_cita='C-1005';
SET @aten=LAST_INSERT_ID();
INSERT INTO diagnostico_atencion (atencion_id,diagnostico_id,observaciones) SELECT @aten,id,'Diagnóstico principal' FROM diagnostico_cie10 WHERE codigo='I10';
INSERT INTO receta (atencion_medica_id,fecha_creacion) VALUES (@aten,DATE_ADD(NOW(),INTERVAL -3 DAY));
SET @rec=LAST_INSERT_ID();
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 tableta cada 24 horas','30 días' FROM medicamento WHERE nombre_medicamento='Losartán' AND concentracion='50mg';

INSERT INTO triaje (peso_kg,talla_metros,presion_arterial,temperatura_celsius,frecuencia_cardiaca_lpm,fecha_hora,enfermero_id) SELECT 74.0,1.7,'118/76',36.7,74,DATE_ADD(NOW(),INTERVAL -2 DAY),id FROM persona WHERE dni='45010102';
SET @tri=LAST_INSERT_ID();
INSERT INTO atencion_medica (cita_asociada_id,triaje_id,historia_clinica_id,analisis,indicaciones,fecha_hora,completada)
SELECT c.id,@tri,h.id,'Dolor de cabeza frecuente','Dormir 8 horas; control en 15 días',DATE_ADD(NOW(),INTERVAL -2 DAY),TRUE FROM cita_medica c JOIN historia_clinica h ON h.paciente_id=c.paciente_id WHERE c.codigo_cita='C-1006';
SET @aten=LAST_INSERT_ID();
INSERT INTO diagnostico_atencion (atencion_id,diagnostico_id,observaciones) SELECT @aten,id,'Diagnóstico principal' FROM diagnostico_cie10 WHERE codigo='R51';
INSERT INTO receta (atencion_medica_id,fecha_creacion) VALUES (@aten,DATE_ADD(NOW(),INTERVAL -2 DAY));
SET @rec=LAST_INSERT_ID();
INSERT IGNORE INTO medicamento_recetado (id_medicamento,id_receta,dosis,duracion_tratamiento) SELECT id,@rec,'1 tableta cada 8 horas','3 días' FROM medicamento WHERE nombre_medicamento='Paracetamol' AND concentracion='500mg';

-- ---------------------------------------------------------------------
-- 12) Órdenes de laboratorio en distintos estados de la muestra
-- ---------------------------------------------------------------------
INSERT IGNORE INTO orden_laboratorio (codigo_orden,paciente_id,medico_solicitante_id,examen_id,estado_muestra,ruta_pdf_resultado,fecha_toma_muestra,fecha_resultado,entregado_impreso,atencion_medica_id)
SELECT 'OL-3001',(SELECT id FROM persona WHERE dni='40112233'),(SELECT id FROM persona WHERE dni='42010101'),(SELECT id FROM servicio_medico WHERE codigo='LAB-HEM'),'RESULTADO_RECIBIDO','https://vizvall.example/resultados/OL-3001.pdf',DATE_ADD(NOW(),INTERVAL -18 DAY),DATE_ADD(NOW(),INTERVAL -17 DAY),TRUE,(SELECT a.id FROM atencion_medica a JOIN cita_medica c ON c.id=a.cita_asociada_id WHERE c.codigo_cita='C-1001' LIMIT 1);
INSERT IGNORE INTO orden_laboratorio (codigo_orden,paciente_id,medico_solicitante_id,examen_id,estado_muestra,ruta_pdf_resultado,fecha_toma_muestra,fecha_resultado,entregado_impreso,atencion_medica_id)
SELECT 'OL-3002',(SELECT id FROM persona WHERE dni='40112235'),(SELECT id FROM persona WHERE dni='43010101'),(SELECT id FROM servicio_medico WHERE codigo='LAB-ORI'),'ENTREGADA_AL_PACIENTE','https://vizvall.example/resultados/OL-3002.pdf',DATE_ADD(NOW(),INTERVAL -13 DAY),DATE_ADD(NOW(),INTERVAL -12 DAY),TRUE,(SELECT a.id FROM atencion_medica a JOIN cita_medica c ON c.id=a.cita_asociada_id WHERE c.codigo_cita='C-1002' LIMIT 1);
INSERT IGNORE INTO orden_laboratorio (codigo_orden,paciente_id,medico_solicitante_id,examen_id,estado_muestra,ruta_pdf_resultado,fecha_toma_muestra,fecha_resultado,entregado_impreso,atencion_medica_id)
SELECT 'OL-3003',(SELECT id FROM persona WHERE dni='40112241'),(SELECT id FROM persona WHERE dni='43010104'),(SELECT id FROM servicio_medico WHERE codigo='LAB-PER'),'ENVIADA_A_LABORATORIO',NULL,DATE_ADD(NOW(),INTERVAL -2 DAY),NULL,FALSE,(SELECT a.id FROM atencion_medica a JOIN cita_medica c ON c.id=a.cita_asociada_id WHERE c.codigo_cita='C-1005' LIMIT 1);
INSERT IGNORE INTO orden_laboratorio (codigo_orden,paciente_id,medico_solicitante_id,examen_id,estado_muestra,ruta_pdf_resultado,fecha_toma_muestra,fecha_resultado,entregado_impreso,atencion_medica_id)
SELECT 'OL-3004',(SELECT id FROM persona WHERE dni='40112242'),(SELECT id FROM persona WHERE dni='42010103'),(SELECT id FROM servicio_medico WHERE codigo='LAB-GLU'),'MUESTRA_TOMADA',NULL,DATE_ADD(NOW(),INTERVAL -1 DAY),NULL,FALSE,(SELECT a.id FROM atencion_medica a JOIN cita_medica c ON c.id=a.cita_asociada_id WHERE c.codigo_cita='C-1006' LIMIT 1);
INSERT IGNORE INTO orden_laboratorio (codigo_orden,paciente_id,medico_solicitante_id,examen_id,estado_muestra,ruta_pdf_resultado,fecha_toma_muestra,fecha_resultado,entregado_impreso,atencion_medica_id)
SELECT 'OL-3005',(SELECT id FROM persona WHERE dni='40112238'),(SELECT id FROM persona WHERE dni='42010102'),(SELECT id FROM servicio_medico WHERE codigo='LAB-TSH'),'ENVIADA_A_LABORATORIO',NULL,DATE_ADD(NOW(),INTERVAL -4 DAY),NULL,FALSE,NULL;

-- ---------------------------------------------------------------------
-- Resumen rápido
-- ---------------------------------------------------------------------
SELECT estado_pago, COUNT(*) AS cantidad FROM pago GROUP BY estado_pago ORDER BY estado_pago;
SELECT tipo_persona, COUNT(*) AS cantidad FROM persona GROUP BY tipo_persona;
SELECT COUNT(*) AS horarios_libres FROM horario_disponibilidad WHERE esta_reservado = FALSE;


-- #####################################################################
-- ##  04_backfill_historia_clinica.sql
-- #####################################################################
-- =====================================================================
--  04_backfill_historia_clinica.sql
--  Corrige pacientes que quedaron SIN historia_clinica (bug de
--  PacienteBLImpl.insertar(): antes no se creaba automáticamente).
--  Es IDEMPOTENTE: solo inserta para los pacientes que aún no tienen
--  una historia_clinica asociada, así que se puede ejecutar las veces
--  que haga falta, incluso sobre una base de datos ya en uso (no borra
--  nada ni requiere recrear la base).
-- =====================================================================
USE vizzval;

INSERT INTO historia_clinica (paciente_id, fecha_apertura, antecedente_medico)
SELECT p.id, CURDATE(), 'NINGUNO'
FROM paciente p
LEFT JOIN historia_clinica h ON h.paciente_id = p.id
WHERE h.id IS NULL;

-- Verificación: debe devolver 0 filas si ya no quedan pacientes sin historia.
SELECT p.id, pe.dni, pe.nombres, pe.apellidos
FROM paciente p
JOIN persona pe ON pe.id = p.id
LEFT JOIN historia_clinica h ON h.paciente_id = p.id
WHERE h.id IS NULL;
