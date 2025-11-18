package com.prakash.ride;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.VolleyError;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText pickupLocation;
    private TextInputEditText dropOffLocation;
    private Button comparePricesButton;
    private LinearLayout resultsContainer;
    private RestApi restApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pickupLocation = findViewById(R.id.pickupLocation);
        dropOffLocation = findViewById(R.id.dropOffLocation);
        comparePricesButton = findViewById(R.id.comparePricesButton);
        resultsContainer = findViewById(R.id.resultsContainer);
        restApi = new RestApi(this);

        comparePricesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pickup = pickupLocation.getText().toString();
                String dropOff = dropOffLocation.getText().toString();

                if (pickup.isEmpty() || dropOff.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter both pickup and drop-off locations.", Toast.LENGTH_SHORT).show();
                    return;
                }

                restApi.getRidePrices(pickup, dropOff, new RestApi.VolleyCallback() {
                    @Override
                    public void onSuccess(JSONObject result) {
                        try {
                            resultsContainer.removeAllViews();
                            JSONObject ola = result.getJSONObject("ola");
                            JSONObject uber = result.getJSONObject("uber");
                            JSONObject rapido = result.getJSONObject("rapido");

                            addRideOption("Ola", ola.getString("price"), ola.getString("time"), ola.getString("type"));
                            addRideOption("Uber", uber.getString("price"), uber.getString("time"), uber.getString("type"));
                            addRideOption("Rapido", rapido.getString("price"), rapido.getString("time"), rapido.getString("type"));

                            resultsContainer.setVisibility(View.VISIBLE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(VolleyError error) {
                        Toast.makeText(MainActivity.this, "Error fetching ride prices.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void addRideOption(String provider, String price, String time, String type) {
        View rideOptionView = getLayoutInflater().inflate(R.layout.ride_option_item, resultsContainer, false);

        TextView providerName = rideOptionView.findViewById(R.id.providerName);
        TextView priceText = rideOptionView.findViewById(R.id.price);
        TextView timeText = rideOptionView.findViewById(R.id.time);
        TextView typeText = rideOptionView.findViewById(R.id.type);
        Button bookButton = rideOptionView.findViewById(R.id.bookButton);

        providerName.setText(provider);
        priceText.setText(price);
        timeText.setText(time);
        typeText.setText(type);
        bookButton.setText("Book " + provider);

        bookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pickup = pickupLocation.getText().toString();
                String dropOff = dropOffLocation.getText().toString();
                if (provider.equals("Uber")) {
                    Uri uri = Uri.parse("uber://?action=setPickup&pickup[formatted_address]=" + pickup + "&dropoff[formatted_address]=" + dropOff);
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Deep link for " + provider + " is not available.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        resultsContainer.addView(rideOptionView);
    }
}
