package sasf.net.omapi.utils;

public class Globales {
	
	public final static String SCHEMA = "public";
	
	public final static String ESTADO_ACTIVO = "A";
	public final static String ESTADO_INACTIVO = "I";
	public final static String ESTADO_ANULADO = "N";
	
	public final static String SI = "S";
    public final static String NO = "N";
    
    public final static String ENVIADO = "E";
    public final static String LEIDO = "L";
	
    public final static String ENVIADO_POR_COLABORADOR = "C";
    public final static String ENVIADO_POR_PACIENTE = "P";
    
	public final static Integer CODIGO_APLICACION = 200;
	
	
	//Secuencias  primarias
	
	//Secuencias por licenciatarios
	public final static Integer CODIGO_SECUENCIA_NOTIFICACIONES_NATIVAS = 1;
	public final static Integer CODIGO_SECUENCIA_CABECERA_MENSAJE = 2;
	
    public static final int CANTIDAD_ELEMENTOS_PAGINA = 30;
    
	public static final Integer CODIGO_APLICACION_AGE = 1;
	public static final Integer CODIGO_APLICACION_HAS = 200;//NEW
	
	public static final Integer NIVEL_1 = 1;
	
	public static final String USUARIO_TIPO_REGISTRO_GMAIL="G";
	public static final String USUARIO_TIPO_REGISTRO_FACEBOOK="F";
	public static final String USUARIO_TIPO_REGISTRO_NORMAL="R";
	public static final String USUARIO_TIPO_REGISTRO_A="A";
	
	public static final String NTF_FRECUENCIA_ENVIO_DIARIA= "D";
	public static final String NTF_FRECUENCIA_ENVIO_SEMANAL= "S";
	public static final String NTF_FRECUENCIA_ENVIO_MENSUAL= "A";
	public static final String NTF_FRECUENCIA_ENVIO_ANUAL= "A";
	
	public static final String NTF_PERIODO_ENVIO_INMEDIATO = "IN";
	public static final String NTF_PERIODO_ENVIO_FECHA_HORA = "FH";
	public static final String NTF_PERIODO_ENVIO_PERSONALIZADO = "PE";
	
	public static final String TIPO_PAQUETE_I = "I";
	public static final String TIPO_PAQUETE_V = "V";
	
	public static final String TIPO_EXCEPCION_F = "F";
	public static final String TIPO_EXCEPCION_N = "N";
	
	public static final String ACCION_MENSAJE_D = "D";
	public static final String ACCION_MENSAJE_C = "C";
	
	public static final String PRINCIPAL = "P";
	public static final String SECUNDARIO = "S";
	
	public static final String TIPO_DATO_VARCHAR = "V";
	public static final String TIPO_DATO_INT = "I";
	public static final String TIPO_DATO_N = "N";
	public static final String TIPO_DATO_DATE = "D";
	
	public static final String TIPO_I = "I";
	public static final String TIPO_E = "E";
	
	public static final String TIPO_TRANSACCION_D = "D";
	public static final String TIPO_TRANSACCION_C = "C";
	public static final String TIPO_TRANSACCION_O = "O";
	
	public static final String TIPO_FIRMA_A = "A";
	public static final String TIPO_FIRMA_T = "T";
	
	public static final String NTF_TIPO_DE_NOTIFICACION_MANUAL = "M";
	public static final String NTF_TIPO_DE_NOTIFICACION_AUTOMATICA = "A";
	
	public static final String NTF_ASUNTO_RESET_CORREO = "Recuperación de contraseña";
	public static final String MENSAJE_RESET_EXITOSO= "Se ha enviado una contraseña temporal al correo";
	public static final String MENSAJE_OMNI= "En Omni Hospital continuamos, ¡Honrando la Vida!";
	public static final String ASUNTO_CREACION_CITA= "CITA MEDICA APP OMNI";
	public static final String ASUNTO_CREACION_CITA_PACIENTE= "CITA MEDICA OMNIHOSPITAL";
	public static final String ASUNTO_REAGENDACION_CITA= "Reagendación de cita";
	public static final String ASUNTO_CANCELACION_CITA= "CANCELACION CITA MEDICA OMNIHOSPITAL";
	public static final String ASUNTO_DEVOLUCION_PAGO_CANCELAMIENTO_AGENDA= "Información de devolución por cancelamiento cita";
	//Secuencia primaria
	public static final Integer CODIGO_SECUENCIA_LICENCIATARIO = 1;
	public static final Integer CODIGO_SECUENCIA_APLICACION = 2;
	public static final Integer CODIGO_SECUENCIA_TRANSACCION = 3;
	public static final Integer CODIGO_SECUENCIA_CLASE_CONTRIBUYENTE = 4;
	public static final Integer CODIGO_SECUENCIA_DIA_FERIADO = 5;
	public static final Integer CODIGO_SECUENCIA_IDIOMA = 6;
	public static final Integer CODIGO_SECUENCIA_FRANQUICIA = 7;
	public static final Integer CODIGO_SECUENCIA_MENSAJE = 8;
	public static final Integer CODIGO_SECUENCIA_MONEDA = 9;
	public static final Integer CODIGO_SECUENCIA_LOCALIDAD = 10;
	public static final Integer CODIGO_SECUENCIA_PAIS = 11;
	public static final Integer CODIGO_SECUENCIA_PARAMETRO_VIGENCIA = 12;
	public static final Integer CODIGO_SECUENCIA_SISTEMA = 13;
	public static final Integer CODIGO_SECUENCIA_TIPO_IDENTIFICACION = 14;
	public static final Integer CODIGO_SECUENCIA_TIPO_DIRECCION = 15;
	public static final Integer CODIGO_SECUENCIA_TIPO_LOCALIDAD = 16;
	public static final Integer CODIGO_SECUENCIA_PARAMETRO_GENERAL = 17;
	public static final Integer CODIGO_SECUENCIA_ESPECIALIDADES = 18;//NEW
	public static final Integer CODIGO_SECUENCIA_SEGUROS = 19;//NEW
	public static final Integer CODIGO_SECUENCIA_PAGOS_LOGS = 20;//NEW
	
	//Secuencias por licenciatario
	public static final Integer CODIGO_SECUENCIA_PERFIL = 1;
	public static final Integer CODIGO_SECUENCIA_USUARIO = 2;
	public static final Integer CODIGO_SECUENCIA_DEPARTAMENTO = 3;
	public static final Integer CODIGO_SECUENCIA_DIRECCION = 4;
	public static final Integer CODIGO_SECUENCIA_FERIADO_EXCEPCION = 5;
	public static final Integer CODIGO_SECUENCIA_FAVORITO = 6;
	public static final Integer CODIGO_SECUENCIA_FIRMA_DIGITAL = 7;
	public static final Integer CODIGO_SECUENCIA_FORMA_PAGO = 8;
	public static final Integer CODIGO_SECUENCIA_FORMA_PAGO_INST_FINAN = 9;
	public static final Integer CODIGO_SECUENCIA_INSTITUCION_FINANCIERA = 10;
	public static final Integer CODIGO_SECUENCIA_LICEN_PARAM_VIGENCIA = 11;
	public static final Integer CODIGO_SECUENCIA_MONEDA_COTIZACION = 12;
	public static final Integer CODIGO_SECUENCIA_PERFIL_TRX = 13;
	public static final Integer CODIGO_SECUENCIA_PERSONA = 14;
	public static final Integer CODIGO_SECUENCIA_RUTA = 15;
	public static final Integer CODIGO_SECUENCIA_PUNTO_EMISION = 16;
	public static final Integer CODIGO_SECUENCIA_SUB_APLICACION = 17;
	public static final Integer CODIGO_SECUENCIA_SUCURSAL = 18;
	public static final Integer CODIGO_SECUENCIA_TIPO_SUCURSAL = 19;
	public static final Integer CODIGO_SECUENCIA_USUARIO_PARAM_VIGENCIA = 20;
	public static final Integer CODIGO_SECUENCIA_USUARIO_PERFIL = 21;
	public static final Integer CODIGO_SECUENCIA_ARCHIVOS_MULTIMEDIA = 22;
	public static final Integer CODIGO_SECUENCIA_NOTIFICACIONES_PUSH = 23;
	public static final Integer CODIGO_SECUENCIA_UNIDAD_TIEMPO = 24;
	public static final Integer CODIGO_SECUENCIA_TIPO_PERSONA = 25;
	public static final Integer CODIGO_SECUENCIA_LOG_ERROR = 26;
	public static final Integer CODIGO_SECUENCIA_LOG_USUARIO = 27;
	public static final Integer CODIGO_SECUENCIA_MODALIDAD = 28;
	public static final Integer CODIGO_SECUENCIA_DETALLE_CITA = 11;//NEW
	public static final Integer CODIGO_SECUENCIA_METODOS_PAGO = 12;//NUEVA SECUENCIA PARA TABLA METODOS_PAGO
	public final static Integer CODIGO_SECUENCIA_AGENDA= 1;
	public final static Integer CODIGO_SECUENCIA_PAGO= 2;
	
	//SECUENCIAS HAS
	public final static Integer CODIGO_SECUENCIA_SOLICITUD_EXAMEN_CAB= 7;
	public final static Integer CODIGO_SECUENCIA_SOLICITUD_EXAMEN_DET= 8;


	public final static String SOLICITUD_MEDICA_IMAGENES = "I";
	public final static String SOLICITUD_MEDICA_LABORATORIO = "L";
	public final static String SOLICITUD_MEDICA_HISTORIA= "H";
	
	public final static String SOLICITUD_EXAMEN_LABORATORIO="L";
	public final static String SOLICITUD_EXAMEN_RAYOS_X="X";
	public final static String SOLICITUD_EXAMEN_RESONANCIA="R";
	public final static String SOLICITUD_EXAMEN_TOMOGRAFIA="T";
	public final static String SOLICITUD_EXAMEN_GINECOLOGIA="G";
	public final static String SOLICITUD_EXAMEN_IMAGENES="I";

	public final static String ESTADO_SOLICITUD_EXAMEN_PENDIENTE= "P";
	public final static String ESTADO_SOLICITUD_EXAMEN_PROCESADO= "R";
	
	public final static Integer CODIGO_CORREO_LABORATORIO = 1;
	public final static Integer CODIGO_CORREO_HISTORIA_CLINICA = 2;
	public final static Integer CODIGO_CORREO_IMAGENES = 3;
	public final static Integer CODIGO_CORREO_LABORATORIO_MEDICO = 4;
	public final static Integer CODIGO_CORREO_IMAGENES_MEDICO = 5;

	
	public final static String ASUNTO_SOLICITUD_MEDICA = "Solicitud médica";	
	public final static String ASUNTO_SOLICITUD_LABORATORIO = "Solicitud laboratorio";
	public final static String ASUNTO_SOLICITUD_IMAGEN = "Solicitud imágenes";	
	public final static String ASUNTO_SOLICITUD_HISTORIA = "Solicitud historia clínica";
	public final static String ASUNTO_SOLICITUD_EXAMENES = "Solicitud exámenes";
	public final static String ASUNTO_PAGO_PAYPHONE = "Pago de agenda";
	
	
	public final static String ESTADO_AGENDA_FINALIZADA = "F";
	public final static String ESTADO_AGENDA_PROGRAMADA = "P";
	public final static String ESTADO_AGENDA_PENDIENTE = "E";
	public final static String ESTADO_AGENDA_CANCELADA = "C";
	public final static String ESTADO_AGENDA_INGRESADA = "I";
	public final static String ESTADO_AGENGA_PAGADA = "D";

	public final static String ESTADO_PAGO_PENDIENTE = "P";
	public final static String ESTADO_PAGO_PAGADO = "A";

	public final static String CORREO_OMNI="anarjumb@gmail.com";
	
	public final static Integer CODIGO_FORMA_DE_PAGO= 2;
	public final static Integer CODIGO_LICEN_FORMA_DE_PAGO= 1;

	public final static String GENERO_MASCULINO = "M";
	public final static String GENERO_FEMENINO = "F";
	public final static String ESTADO_CIVIL_SOLTERO = "S";
	public final static String ESTADO_CIVIL_CASADO = "C";
	public final static String ESTADO_CIVIL_VIUDO = "V";
}

