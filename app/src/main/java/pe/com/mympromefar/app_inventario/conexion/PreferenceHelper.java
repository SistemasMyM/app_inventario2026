package pe.com.mympromefar.app_inventario.conexion;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceHelper {

    private final String INTRO = "intro";
    private final String NAME = "name";
    private final String IDUSUARIO = "idusuario";
    private final String IDUNIDAD = "idunidad";
    private final String IDALMACEN = "idalmacen";
    private final String IDCANAL = "idcanal";
    private final String IDZONA = "idzona";
    private final String IDVENDEDOR = "idvendedor";
    private final String NIGV = "nigv";
    private final String BEDIT = "bedita";
    private final String BCAM = "bcamara";
    private final String BTERCEROS = "bterceros";
    private SharedPreferences app_prefs;
    private Context context;

    public PreferenceHelper(Context context) {
        app_prefs = context.getSharedPreferences("shared",
                Context.MODE_PRIVATE);
        this.context = context;
    }

    public void putIsLogin(boolean loginorout) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putBoolean(INTRO, loginorout);
        edit.commit();
    }
    public boolean getIsLogin() {
        return app_prefs.getBoolean(INTRO, false);
    }

    public void putName(String loginorout) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(NAME, loginorout);
        edit.commit();
    }
    public String getName() {
        return app_prefs.getString(NAME, "");
    }

    public void putUnidad(String loginorout) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(IDUNIDAD, loginorout);
        edit.commit();
    }
    public String getUnidad() {
        return app_prefs.getString(IDUNIDAD, "");
    }

    public void putUsuario(String idusuario) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(IDUSUARIO, idusuario);
        edit.commit();
    }
    public String getUsuario() {
        return app_prefs.getString(IDUSUARIO, "");
    }

    public void putAlmacen(String idalmacen) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(IDALMACEN, idalmacen);
        edit.commit();
    }
    public String getAlmacen() {
        return app_prefs.getString(IDALMACEN, "");
    }

    public void putCanal(String idcanal) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(IDCANAL, idcanal);
        edit.commit();
    }
    public String getCanal() {
        return app_prefs.getString(IDCANAL, "");
    }

    public void putZona(String idzona) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(IDZONA, idzona);
        edit.commit();
    }
    public String getZona() {
        return app_prefs.getString(IDZONA, "");
    }

    public void putVendedor(String idvendedor) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(IDVENDEDOR, idvendedor);
        edit.commit();
    }
    public String getVendedor() {
        return app_prefs.getString(IDVENDEDOR, "");
    }

    public void putNigv(String igv) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putString(NIGV, igv);
        edit.commit();
    }
    public String getNigv() {
        return app_prefs.getString(NIGV, "0");
    }
    public void putBedita(Boolean bedita) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putBoolean(BEDIT, bedita);
        edit.commit();
    }
    public Boolean getBedita() {
        return app_prefs.getBoolean(BEDIT, false);
    }

    public void putBcamara(Boolean bcamara) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putBoolean(BCAM, bcamara);
        edit.commit();
    }
    public Boolean getBcamara() {
        return app_prefs.getBoolean(BCAM, false);
    }

    public void putBterceros(Boolean bterceros) {
        SharedPreferences.Editor edit = app_prefs.edit();
        edit.putBoolean(BTERCEROS, bterceros);
        edit.commit();
    }
    public Boolean getBterceros() {
        return app_prefs.getBoolean(BTERCEROS, false);
    }
}
