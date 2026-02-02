package com.example.kream;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnEmergency, btnSubmit, btnUploadImage;
    Spinner spinnerCategory;
    EditText etDescription;
    Switch switchAnonymous;
    ImageView ivPreview;
    Uri selectedImageUri;

    // Image picker launcher
    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            selectedImageUri = result.getData().getData();
                            ivPreview.setImageURI(selectedImageUri);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        btnEmergency = findViewById(R.id.btnEmergency);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etDescription = findViewById(R.id.etDescription);
        switchAnonymous = findViewById(R.id.switchAnonymous);
        ivPreview = findViewById(R.id.ivPreview);

        // Emergency dialer
        btnEmergency.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:911")))
        );

        // Image upload
        btnUploadImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Submit report
        btnSubmit.setOnClickListener(v -> {
            String category = spinnerCategory.getSelectedItem().toString();
            String description = etDescription.getText().toString().trim();
            boolean anonymous = switchAnonymous.isChecked();

            if (category.equals("Select Incident Type")) {
                Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
                return;
            }

            if (description.isEmpty()) {
                Toast.makeText(this, "Please describe the incident", Toast.LENGTH_SHORT).show();
                return;
            }

            String msg = anonymous ? "Anonymous report submitted" : "Report submitted";
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();

            // Reset form
            spinnerCategory.setSelection(0);
            etDescription.setText("");
            switchAnonymous.setChecked(true);
            ivPreview.setImageResource(0);
            selectedImageUri = null;
        });
    }
}
