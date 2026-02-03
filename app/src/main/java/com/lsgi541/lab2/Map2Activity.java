package com.lsgi541.lab2;

import android.content.Intent;
import android.graphics.Color;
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
import com.esri.arcgisruntime.geometry.Envelope;
import com.esri.arcgisruntime.layers.FeatureLayer;
import com.esri.arcgisruntime.loadable.LoadStatus;
import com.esri.arcgisruntime.mapping.ArcGISMap;
import com.esri.arcgisruntime.mapping.BasemapStyle;
import com.esri.arcgisruntime.mapping.Viewpoint;
import com.esri.arcgisruntime.mapping.view.LocationDisplay;
import com.esri.arcgisruntime.mapping.view.MapView;
import com.esri.arcgisruntime.symbology.SimpleMarkerSymbol;
import com.esri.arcgisruntime.symbology.SimpleRenderer;

public class Map2Activity extends AppCompatActivity {

    private MapView mySecond_MapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initSecondMapView();
        initToMap1Button();
    }

    private void initSecondMapView() {
        // Set the API key at the most beginning
        ArcGISRuntimeEnvironment.setApiKey(getString(R.string.arcgis_api_key));
        mySecond_MapView = findViewById(R.id.mySecondMapView);
        // Create a map to be set onto the MapView widget, set a basemap style to it as its initialization
        ArcGISMap map = new ArcGISMap(BasemapStyle.ARCGIS_LIGHT_GRAY);
        // Get the service from URL
        ServiceFeatureTable featureService = new ServiceFeatureTable(getString(R.string.arcgis_service_hk_public_open_space_url));
        // Create a local feature layer with data from the online hosted service
        FeatureLayer featureLayer = new FeatureLayer(featureService);
        SimpleMarkerSymbol pointSymbol = new SimpleMarkerSymbol(
                SimpleMarkerSymbol.Style.CROSS,
                Color.RED,
                8
        );
        SimpleRenderer renderer = new SimpleRenderer(pointSymbol);
        featureLayer.setRenderer(renderer);
        // Add the feature layer onto the map
        map.getOperationalLayers().add(featureLayer);
        // Set the map to be shown on the MapView widget
        mySecond_MapView.setMap(map);
        // Set the initial position when the MapView is loaded
        mySecond_MapView.setViewpoint(new Viewpoint(22.305, 114.1795, 100000)); //PolyU coordinate in WGS84, scale 5000

        featureLayer.addDoneLoadingListener(() -> {
            if (featureLayer.getLoadStatus() == LoadStatus.LOADED) {
                Envelope extent = featureLayer.getFullExtent();
                if (extent != null) {

                    double padding = 0.1;
                    double xmin = extent.getXMin() - (extent.getWidth() * padding);
                    double xmax = extent.getXMax() + (extent.getWidth() * padding);
                    double ymin = extent.getYMin() - (extent.getHeight() * padding);
                    double ymax = extent.getYMax() + (extent.getHeight() * padding);

                    Envelope paddedExtent = new Envelope(xmin, ymin, xmax, ymax, extent.getSpatialReference());

                    mySecond_MapView.setViewpointAsync(new Viewpoint(paddedExtent));
                }
            }
        });

    }

    private void initToMap1Button() {
        // define when button is clicked
        Button button_toAnotherActivity = (Button) findViewById(R.id.toMap1Button);
        button_toAnotherActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // goto another Activity
                finish();
            }
        });
    }


    @Override
    protected void onPause() {
        mySecond_MapView.pause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mySecond_MapView.resume();
    }

    @Override
    protected void onDestroy() {
        mySecond_MapView.dispose();
        super.onDestroy();
    }

}