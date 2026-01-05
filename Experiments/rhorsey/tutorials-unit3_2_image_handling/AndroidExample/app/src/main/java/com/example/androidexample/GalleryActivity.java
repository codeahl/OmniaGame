package com.example.androidexample;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;

import java.util.ArrayList;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private GalleryAdapter adapter;
    private ProgressBar progressBar;
    private static final String BASE_URL = "http://10.0.2.2:8080/images/";
    private List<Bitmap> imageBitmaps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        recyclerView = findViewById(R.id.galleryRecyclerView);
        progressBar = findViewById(R.id.progressBar);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new GalleryAdapter(this);
        recyclerView.setAdapter(adapter);

        // Initialize image list
        imageBitmaps = new ArrayList<>();

        // Load images
        loadImages();
    }

    private void loadImages() {
        progressBar.setVisibility(View.VISIBLE);
        
        // For this example, we'll load images 1 through 5
        // In a real app, you would get this list from your server
        for (int i = 1; i <= 5; i++) {
            String imageUrl = BASE_URL + i;
            loadImage(imageUrl, i);
        }
    }

    private void loadImage(String url, final int index) {
        ImageRequest imageRequest = new ImageRequest(
            url,
            new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    // Add the bitmap to our list
                    imageBitmaps.add(response);
                    
                    // Update the adapter with the new image
                    adapter.setImages(imageBitmaps);
                    
                    // Hide progress bar when all images are loaded
                    if (index == 5) { // Since we're loading 5 images
                        progressBar.setVisibility(View.GONE);
                    }
                }
            },
            0, // Width, set to 0 to get the original width
            0, // Height, set to 0 to get the original height
            ImageView.ScaleType.FIT_XY, // ScaleType
            Bitmap.Config.RGB_565, // Bitmap config
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Toast.makeText(GalleryActivity.this, 
                        "Error loading image " + index + ": " + error.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                    
                    // Hide progress bar on error
                    progressBar.setVisibility(View.GONE);
                }
            }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(imageRequest);
    }
} 