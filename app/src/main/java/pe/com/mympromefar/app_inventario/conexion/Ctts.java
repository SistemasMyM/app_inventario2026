package pe.com.mympromefar.app_inventario.conexion;

public class Ctts {
    /**
     * web service url
     * @author andy
     */
    public class Serv {
        //public static final String BASE_URL = "http://192.168.1.6:8080/distribuidora/movil/";
        //public static final String BASE_URL = "http://192.168.1.131:8080/distribuidora/movil/";
        //public static final String BASE_URL = "http://190.187.84.234:8080/distribuidora/movil/";
        //public static final String BASE_URL = "http://10.0.2.2:8080/distribuidora/movil/";
        //public static final String BASE_URL = "http://192.168.68.110:8080/distribuidora/movil/";
        public static final String BASE_URL = "http://192.168.1.200:8080/distribuidora/movil/";
        //public static final String BASE_URL = "http://192.168.68.107:8080/distribuidora/movil/";


        public static final String LOGIN= BASE_URL + "ServletLoginInventario";
        public static final String LISTADO_ACTIVIDADES_BY_IDALMACEN_FECHAS_IDUSUARIO= BASE_URL + "ServletListaActividadesSinInventario";
        public static final String LISTADO_ACTIVIDAD_BY_IDACTIVIDAD_IDUSUARIO= BASE_URL + "ServleDetalleActividad";
        public static final String VALIDAR_PRIORIDAD_CORTE =
                BASE_URL + "ServletValidarPrioridadCorte";

        public static final String REGISTRAR_ACTIVIDAD_BY_IDACTIVIDAD_COBSERVACION_IDUSUARIO = BASE_URL + "ServletRegistrarActividad";
        public static final String REGISTRAR_DETALLE_ACTIVIDAD_BY_IDDETALLE_BREVISADO_NCANTIDAD_DFECFISICO_IDLOTE = BASE_URL + "ServletRegistrarDetalleActividad";

        public static final String VERIFICAR_ACTIVIDAD_BY_IDACTIVIDAD = BASE_URL + "ServletVerificarActividad";
        public static final String CONSULTA_STOCK_BY_IDPRODUCTO = BASE_URL + "ServletConsultaExistenciaProducto";
        public static final String CONSULTA_UBICACION_BY_CODIGO_IDLOTE = BASE_URL + "ServletConsultaUbicacion";
        public static final String GENERACION_CONTROL_TEMPERATURA_BY_IDLMACEN = BASE_URL + "ServletGeneracionControlTemperatura";
        public static final String GENERACION_INVENTARIO_PRODUCTO_BY_IDALMACEN_IDUSUARIO_IDPRODUCTO = BASE_URL + "ServletGenerarInventario";

        public static final String IMAGEN_BY_IDPRODUCTO = BASE_URL + "ServletImagenProducto";

        public static final String REPORTE_FACTURA_BY_CSERIE_CNUMERO = BASE_URL + "ServletReporteVenta";

        public static final String EXISTENCIA_LISTA_BY_IDALMACEN_BY_IDCANAL_BY_CRITERIO_BY_UNIDAD = BASE_URL + "ServletListadoExistenciaNuevo";

        public static final String REGISTRO_SALIDA_BY_CSERIE_CNUMERO= BASE_URL + "ServletPendientesPorDocumento";
        public static final String LISTADO_DESPACHOS_BY_IDCHOFER_FECHAS= BASE_URL + "ServletDespachosPorIdChoferPorFechas";
        public static final String LISTADO_DESPACHOS_PENDIENTES_BY_IDCHOFER_FECHAS= BASE_URL + "ServletPendientesPorIdChoferPorFechas";
        public static final String RESUMEN_DETALLE_BY_IDREGSALIDA= BASE_URL + "ServletResumenDetallePedido";
        public static final String REGISTRAR_DESPACHO_BY_IMG= BASE_URL + "ServletRegistarDespacho";
        public static final String REGISTRO_SALIDA_BY_SERIE_NUMERO= BASE_URL + "ServletRegistroPorDocumento";
        public static final String LISTADO_ALMACEN_BY_IDUSUARIO= BASE_URL + "ServletListaAlmacen";
        public static final String LISTADO_PROVEEDOR= BASE_URL + "ServletListaProveedor";
        public static final String LISTADO_TRANSPORTISTA_BY_IDPROVEEDOR= BASE_URL + "ServletListaTransportista";
        public static final String LISTADO_RESPONSABLE_BY_IDALMACEN_IDPROVEEDOR_IDTRANSPORTISTA= BASE_URL + "ServletListaResponsable";
        public static final String LISTADO_INGRESOS_PENDIENTES_BY_IDALMACEN_IDUSUARIO= BASE_URL + "ServletListadoIngresosPendientes";
        public static final String LISTADO_INGRESOS_REVISADOS_BY_IDALMACEN_IDUSUARIO= BASE_URL + "ServletListadoIngresosRevisados";
        public static final String LISTADO_VERIFICAR_INGRESOS_BY_IDALMACEN_IDUSUARIO= BASE_URL + "ServletListadoVerificarIngresos";
        public static final String LISTADO_INCIDENCIA_INGRESO= BASE_URL + "ServletListaIncidenciaIngreso";
        public static final String LISTADO_DETALLE_BY_IDINCIDENCIA= BASE_URL + "ServletListaDetalleIngreso";
        public static final String REGISTRARPROGRAMACION_BY_IDALMACEN_IDPROVEEDOR_IDTRANSPORTISTA= BASE_URL + "ServletProgramacionMercaderia";
        public static final String REGISTRARINGRESO_BY_IDALMACEN_IDPROVEEDOR_IDTRANSPORTISTA_IDRESPONSABLE_CADENA= BASE_URL + "ServletIngresoMercaderia";
        public static final String VERIFICAR_INGRESO_BY_IDINGRESO_IDINCIDENCIA= BASE_URL + "ServletVerificaMercaderia";

        public static final String PROG_LISTADO_BY_FECHA =
                BASE_URL + "ServletListadoProgramacionOrden";

        public static final String REGISTRAR_LLEGADA_BY_IDPROGRAMACION_BY_PERSONAL =
                BASE_URL + "ServletRegistrarLlegadaProgramacion";

        public static final String RECHAZAR_LLEGADA_BY_IDPROGRAMACION =
                BASE_URL + "ServletRechazarLlegadaProgramacion";

        public static final String VERIFICAR_LLEGADA_BY_IDPROGRAMACION =
                BASE_URL + "ServletVerificaProgramacion";

        public static final String REGISTRAR_SALIDA_BY_IDPROGRAMACION_BY_CFECHA =
                BASE_URL + "ServletRegistrarSalidaProgramacion";

        public static final String PROG_PERSONAL_BY_CDOCUMENTO =
                BASE_URL + "ServletConsultarPersonal";

        public static final String LISTADO_INVENTARIO_POR_USUARIO = BASE_URL + "ServletListaInventarioPorUsuario";
        public static final String DETALLE_INVENTARIO_POR_ACTIVIDAD = BASE_URL + "ServletDetalleInventarioPorActividad";
        public static final String REGISTRAR_INVENTARIO_ITEM        = BASE_URL + "ServletActualizarContado";
        public static final String REPORTE_DETALLE_INVENTARIO = BASE_URL + "ServletRegistrarIncidencia";
        public static final String LISTA_AREA_ALMACEN = BASE_URL + "ServletListaAreaAlmacen";
        public static final String LISTA_RACK_ALMACEN = BASE_URL + "ServletListaRackAlmacen";
        public static final String INVENTARIO_RACK = BASE_URL + "ServletInventarioRack";
        public static final String DETALLE_NIVEL = BASE_URL + "ServletDetalleNivelRack";
        public static final String DETALLE_PRODUCTO = BASE_URL + "ServletDetalleProductoUbicacion";

        //SERVLETS PARA COORDINADOR - LISTADO USUARIOS
        public static final String LISTA_PERSONAL = BASE_URL + "ServletListaPersonalTurno";
        public static final String LISTA_PERSONAL_ASIGNACION = BASE_URL + "ServletListaPersonalAsignacion";
        public static final String ACTUALIZAR_DISPONIBILIDAD = BASE_URL + "ServletActualizarDisponibilidadPersonal";
        public static final String LISTA_TIPO_PERSONAL = BASE_URL + "ServletListaTipoPersonal";
        public static final String LISTA_TURNO_PERSONAL = BASE_URL + "ServletListaTurnoPersonal";
        public static final String ACTUALIZAR_TIPO_PERSONAL = BASE_URL + "ServletActualizarTipoPersonal";
        public static final String ACTUALIZAR_TURNO_PERSONAL = BASE_URL + "ServletActualizarTurnoPersonal";


        //-----------------------------------------------------------------------------
        public static final String LISTA_ACTIVIDADES_SIN_ASIGNAR = BASE_URL + "ServletListadoActividadesSinAsignar";
        public static final String ASIGNAR_ACTIVIDAD = BASE_URL + "ServletAsignarActividad";

        public static final String LISTADO_ACTIVIDADES_ALMACEN = BASE_URL + "ServletListadoActividadesAlmacen";
        public static final String REVISAR_ACTIVIDAD_ALMACEN = BASE_URL + "ServletModificarActividadAlmacen";
        public static final String DETALLE_ACTIVIDAD_ALMACEN = BASE_URL + "ServletDetalleActividadAlmacen";

        // ── Módulo Recepción de mercadería ──────────────────────────────
        public static final String TOMAR_PROGRAMACION =
                BASE_URL + "ServletTomarProgramacion";
        public static final String REGISTRAR_RECEPCION =
                BASE_URL + "ServletRegistrarRecepcion";
        public static final String LISTA_MOTIVO_RECEPCION =
                BASE_URL + "ServletListaMotivoRecepcion";
        public static final String REGISTRAR_INCIDENCIA_RECEPCION =
                BASE_URL + "ServletRegistrarIncidenciaRecepcion";
       
    }

    public class Param {
        public static final String ID = "hobby";
        public static final String USERNAME = "LOGIN";
        public static final String PASSWORD = "CLAVE";
        public static final String IDUSU = "IDUSUARIO";
        public static final String IDUNI = "IDUNIDAD";
        public static final String IDUBI = "IDUBIGEO";
        public static final String IDALM = "IDALMACEN";
        public static final String IDCNL = "IDCANAL";
        public static final String IDZON = "IDZONA";
        public static final String IDVEN = "IDVENDEDOR";
        public static final String IDCLI = "IDCLIENTE";
        public static final String IDPRO = "IDPRODUCTO";
        public static final String IDDOC = "IDDOCUMENTO";
        public static final String IDR_S = "IDREGSALIDA";
        public static final String IDOPE = "IDOPERACION";
        public static final String IDCOPE = "COPERACION";
        public static final String IDCOMP= "IDCOMPROBANTE";
        public static final String IDLNA = "IDLINEA";
        public static final String RCODE = "REQ_CODE";
        public static final String CPEDI = "CPEDIDO";
        public static final String MSG   = "MENSAJE";
        public static final String IDDEV = "IDDEVICE";
        public static final String LAT = "LATITUD";
        public static final String LON = "LONGITUD";
    }

    public class Misc{
        public static final int SES_DIAS=1;

        public static final int STOCKEO_INGRESO=1;
        public static final int PICKING=2;
        public static final int INVENTARIO=3;
        public static final int STOCKEO_RACK=4;
        public static final int RESTOCKEO=5;
        public static final int TEMPERATURA=6;
        public static final int ALMACEN_AREQUIPA=1;
    }
}