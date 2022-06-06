package com.example.acessogeodb;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private Button mBotaoBusca;
    private TextView mTextViewDados;
//    Response response;
    private String mAfirmacao;
    private TextView mTextViewCityName;


//    método que busca os dados da cidade na api
//
    private class TarefaBuscaDadosCidades extends AsyncTask<Void, Void, DadosCidade> {
        @Override
        protected DadosCidade doInBackground(Void... params) {
            DadosCidade dadosGeoDB = null;

            OkHttpClient client = new OkHttpClient();
            String url = "https://wft-geo-db.p.rapidapi.com/v1/geo/cities/Q174";
//            String url = "https://wft-geo-db.p.rapidapi.com/v1/geo/cities?namePrefix=arcos";

            Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("X-RapidAPI-Host", "wft-geo-db.p.rapidapi.com")
                .addHeader("X-RapidAPI-Key", "c319c67ee9msh4235207ac907810p106a51jsnfeb0f0c03d49")
                .build();

            Response response = null;
            try {
                response = client.newCall(request).execute();
                String responseBody = response.body().string();

                // parse do item recebido
                JSONObject corpoJson = new JSONObject(responseBody);
                JSONObject dataJsonObject = corpoJson.getJSONObject("data");

                dadosGeoDB = new DadosCidade(
                    dataJsonObject.getString("id"),
                    dataJsonObject.getString("name"),
                    dataJsonObject.getString("region"),
                    dataJsonObject.getString("country"),
                    dataJsonObject.getString("countryCode"),
                    dataJsonObject.getString("elevationMeters"),
                    dataJsonObject.getString("latitude"),
                    dataJsonObject.getString("longitude"),
                    (int) new Integer(dataJsonObject.getString("population"))
                );

//                Log.i(TAG, "doInBackground: " + responseBody);
//                Log.i(TAG, "doInBackground/cidade: " + dataJsonObject.getString("name"));
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
            return dadosGeoDB;
        }

        @Override
        public void onPostExecute(DadosCidade resultado) {
            Log.i(TAG, "onPostExecute: metodo executado");
            if (resultado != null) {
                Log.i(TAG, "onPostExecute: dados recebidos: " + resultado);
                String texto =
                    "Cidade: "      + resultado.getCidade() + "\n"  +
                    "Estado: "      + resultado.getEstado() + "\n"  +
                    "País: "        + resultado.getPais()   + "/"   + resultado.getCod_pais() + "\n" +
                    "Habitantes: "  + resultado.getPopulacao()  + "\n"  +
                    "Altitude: "    + resultado.getElevacao()   + "m"   + "\n" +
                    "Latitude: "    + resultado.getLatitude()   + "\n"  +
                    "Longitude: "   + resultado.getLongitude()  + "\n";
                mTextViewDados = (TextView) findViewById(R.id.input_city_name);
                mTextViewDados.setText(texto);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);




        mTextViewDados = findViewById(R.id.input_city_name);
        mBotaoBusca = (Button) findViewById(R.id.botaoBusca);
        mBotaoBusca.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText ed_txt = (EditText) findViewById(R.id.ipt_city);
                String city_name= ed_txt.getEditableText().toString();
                Log.i(TAG, "INPUT DA CIDADE >>> " + city_name);

                AsyncTask<Void, Void, DadosCidade> tarefa = new TarefaBuscaDadosCidades();
                tarefa.execute();
            }
        });
    }
    public void sair(View view) { finishAffinity();}
}