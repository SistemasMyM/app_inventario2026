package pe.com.mympromefar.app_inventario.parsers;

import android.app.Activity;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import pe.com.mympromefar.app_inventario.conexion.Ctts;
import pe.com.mympromefar.app_inventario.conexion.PreferenceHelper;


public class ParseContent {

    private final String KEY_SUCCESS = "idusuario";
    private final String KEY_MSG = "cmensaje";
    private final String KEY_AddressList = "addressList";
    private final String KEY_DATA = "Data";
    private ArrayList<HashMap<String, String>> hashMap;
    private Activity activity;
    PreferenceHelper preferenceHelper;

    ArrayList<HashMap<String, String>> arraylist;

    public ParseContent(Activity activity) {
        this.activity = activity;
        preferenceHelper = new PreferenceHelper(activity);
    }

    public boolean isSuccess(String response) {
        try {
            Log.d("ResponseLogin","response");
            JSONObject jsonObject = new JSONObject(response);
            if (jsonObject.optString("idusuario").equals("0")) {
                return false;
            } else {
                return true;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getErrorMessage(String response) {
        try {
            JSONObject jsonObject = new JSONObject(response);
            return jsonObject.getString(KEY_MSG);

        } catch (JSONException e) {
            e.printStackTrace();
        }
        return "No data";
    }

    public void saveInfo(String response) {
        preferenceHelper.putIsLogin(true);
        try {
            JSONObject jsonObject = new JSONObject(response);
            String key =jsonObject.getString(KEY_SUCCESS);
            if (key==null) throw new JSONException("Valor no encontrado");
            preferenceHelper.putUsuario(jsonObject.optString((Ctts.Param.IDUSU.toLowerCase())));
            preferenceHelper.putUnidad(jsonObject.optString((Ctts.Param.IDUNI.toLowerCase())));
            preferenceHelper.putAlmacen(jsonObject.optString((Ctts.Param.IDALM.toLowerCase())));
            preferenceHelper.putCanal(jsonObject.optString((Ctts.Param.IDCNL.toLowerCase())));
            preferenceHelper.putZona(jsonObject.optString((Ctts.Param.IDZON.toLowerCase())));
            preferenceHelper.putVendedor(jsonObject.optString(Ctts.Param.IDVEN.toLowerCase()));
            preferenceHelper.putBedita(jsonObject.optBoolean(("bedita")));
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }
    public PreferenceHelper getPreferenceHelper(){
        return preferenceHelper;
    }
}