package com.example.simpleweather;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.simpleweather.databinding.ActivityMainBinding;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

import kotlin.Suppress;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding b;
    private final static String API_KEY = "351ff27eb841e696eb74ada5e3ab1a4f";

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (b.edit.getText().toString().trim().equals("")) {
                    Toast.makeText(MainActivity.this, getString(R.string.enter_your_location), Toast.LENGTH_SHORT).show();
                } else {
                    String city = b.edit.getText().toString();
                    String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric&lang=ru";
                    new GetUrlData().execute(url);
                }
            }
        });
    }
    @SuppressLint("StaticFieldLeak")
    @SuppressWarnings("deprecation")
    private class GetUrlData extends AsyncTask<String, String, String> {

        @SuppressLint("SetTextI18n")
        @Override
        protected void onPreExecute(){
            super.onPreExecute();
            b.result.setText("Wait...");
        }
        @Override
        protected String doInBackground(String... strings) {
            HttpURLConnection connection = null;
            BufferedReader reader = null;
            try{
                URL url = new URL(strings[0]);
                connection = (HttpURLConnection) url.openConnection();
                connection.connect();
                InputStream stream = connection.getInputStream();
                reader = new BufferedReader(new InputStreamReader(stream));

                StringBuilder sb = new StringBuilder();
                String line = "";
                while((line = reader.readLine()) != null){
                    sb.append(line).append("\n");
                }
                return sb.toString();
            } catch(IOException e){
                e.printStackTrace();
            } finally{
                if(connection != null){
                    connection.disconnect();
                }
                if(reader != null){
                    try{
                        reader.close();
                    }catch(IOException e){
                        e.printStackTrace();
                    }
                }
            }
            return null;
        }
        @SuppressLint("SetTextI18n")
        @Override
        protected void onPostExecute(String result){
            super.onPostExecute(result);
            try{
                JSONObject json = new JSONObject(result);

                double temp = json.getJSONObject("main")
                        .getDouble("temp");
                String description = json.getJSONArray("weather")
                        .getJSONObject(0)
                        .getString("description");

                b.result.setText(description);
            }catch(JSONException e){
                e.printStackTrace();
            }

        }
    }
}