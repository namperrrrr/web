package com.example.bt17_3;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ImplicitActivity extends AppCompatActivity {

    ImageButton btnCall, btnCamera, btnSSMS, btnWeb;
    ImageButton btnGallery;
    ImageView imgAnh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_implicit);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        btnCall = findViewById(R.id.btnCall);
        btnCamera = findViewById(R.id.btnCamera);
        btnSSMS = findViewById(R.id.btnSSMS);
        imgAnh = findViewById(R.id.imgAnh);
        btnGallery = findViewById(R.id.btnGallery);
        btnWeb = findViewById(R.id.btnWeb);

        registerForContextMenu(imgAnh);
        
        addAction();
    }

    // --- 1. Option Menu ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_home) {
            showCustomDialog();
            return true;
        } else if (id == R.id.menu_exit) {
            showExitDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // --- 5. Dialog Custom ---
    private void showCustomDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_custom);
        
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText edtName = dialog.findViewById(R.id.edtName);
        Button btnConfirm = dialog.findViewById(R.id.btnConfirm);

        btnConfirm.setOnClickListener(v -> {
            String name = edtName.getText().toString();
            if (!name.isEmpty()) {
                Toast.makeText(this, "Chào bạn: " + name, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Vui lòng nhập tên!", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    // --- 4. Alert Dialog ---
    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận thoát");
        builder.setMessage("Bạn có chắc chắn muốn thoát ứng dụng không?");
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setPositiveButton("Có", (dialog, which) -> finish());
        builder.setNegativeButton("Không", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // --- 3. Context Menu ---
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Tùy chọn ảnh");
        menu.add(0, 101, 0, "Xóa ảnh");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 101) {
            imgAnh.setImageDrawable(null);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void addAction() {
        // --- 2. Popup Menu cho nút Web ---
        btnWeb.setOnClickListener(view -> {
            PopupMenu popup = new PopupMenu(this, btnWeb);
            popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.pop_open) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://daotao.utt.edu.vn")));
                    return true;
                } else if (item.getItemId() == R.id.pop_info) {
                    // ĐÃ FIX: Thêm thông báo ở đây
                    Toast.makeText(this, "Trường Đại học Công nghệ GTVT (UTT)", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
            popup.show();
        });

        // Gọi điện
        btnCall.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:0842094452"))));

        btnSSMS.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("sms:0842094452"));
            intent.putExtra("sms_body", "Chào bạn, mình đang thử ứng dụng Android...");
            startActivity(intent);
        });

        // Chụp ảnh
        btnCamera.setOnClickListener(v -> startActivityForResult(new Intent(MediaStore.ACTION_IMAGE_CAPTURE), 1234));
        
        // Chọn ảnh từ thư viện
        btnGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 5678);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == 1234) {
                Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                imgAnh.setImageBitmap(bitmap);
            } else if (requestCode == 5678) {
                imgAnh.setImageURI(data.getData());
            }
        }
    }
}