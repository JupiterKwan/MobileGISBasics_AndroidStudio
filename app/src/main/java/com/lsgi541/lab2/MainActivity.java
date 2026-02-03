package com.lsgi541.lab2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.esri.arcgisruntime.ArcGISRuntimeEnvironment;
import com.esri.arcgisruntime.data.ServiceFeatureTable;
import com.esri.arcgisruntime.layers.FeatureLayer;
import com.esri.arcgisruntime.mapping.ArcGISMap;
import com.esri.arcgisruntime.mapping.BasemapStyle;
import com.esri.arcgisruntime.mapping.Viewpoint;
import com.esri.arcgisruntime.mapping.view.MapView;

public class MainActivity extends AppCompatActivity {

    private MapView my_MapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initMyMapView();
        initToMap2Button();

    }

    private void initMyMapView() {
        // Set the API key at the most beginning
        ArcGISRuntimeEnvironment.setApiKey(getString(R.string.arcgis_api_key));
        my_MapView = findViewById(R.id.myFirstMapView);
        // Create a map to be set onto the MapView widget, set a basemap style to it as its initialization
        ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_TOPOGRAPHIC);
        // Get the service from URL
        ServiceFeatureTable featureService = new ServiceFeatureTable(getString(R.string.arcgis_service_example_url));
        // Create a local feature layer with data from the online hosted service
        FeatureLayer featureLayer = new FeatureLayer(featureService);
        // Add the feature layer onto the map
        map.getOperationalLayers().add(featureLayer);
        // Set the map to be shown on the MapView widget
        my_MapView.setMap(map);
        // Set the initial position when the MapView is loaded
        my_MapView.setViewpoint(new Viewpoint(22.305, 114.1795, 100000)); //PolyU coordinate in WGS84, scale 5000
    }

    private void initToMap2Button () {
        // define when button is clicked
        Button button_toAnotherActivity = (Button) findViewById(R.id.toMap2Button);
        button_toAnotherActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // goto another Activity
                Intent intent = new Intent(MainActivity.this, Map2Activity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onPause() {
        my_MapView.pause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        my_MapView.resume();
    }

    @Override
    protected void onDestroy() {
        my_MapView.dispose();
        super.onDestroy();
    }
}