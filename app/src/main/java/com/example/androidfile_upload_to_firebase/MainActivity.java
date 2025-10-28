package com.example.androidfile_upload_to_firebase;

import android.os.Bundle;
import android.net.Uri;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
public class MainActivity extends AppCompatActivity {
    public static final int PICK_FILE_REQUEST=101;
    public Uri fileUri;
    public FirebaseStorage storage;
    public StorageReference storageref;
    public Button choosebtn,uploadbtn;
    public EditText editfileurl;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        choosebtn=findViewById(R.id.choosefile);
        uploadbtn=findViewById(R.id.uploadfile);
        editfileurl=findViewById(R.id.filelocation);
        storage=FirebaseStorage.getInstance();
        storageref=storage.getReference();
        choosebtn.setOnClickListener(v->choosefile());
        uploadbtn.setOnClickListener(v->{
            if(fileUri!=null)
            {
                uploadFile(fileUri);
            }
            else {
                Toast.makeText(this, "please choose a file", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void choosefile()
    {
        Intent intent=new Intent();
        intent.setType("*/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent,"select file"),PICK_FILE_REQUEST);
    }
    @Override
    protected  void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_FILE_REQUEST && resultCode==RESULT_OK && data!=null && data.getData()!=null)
        {
            fileUri=data.getData();
            Toast.makeText(this, "file selected", Toast.LENGTH_SHORT).show();
        }
    }
    private void uploadFile(Uri fileUri)
    {
        StorageReference fileRef= storageref.child("uploads/"+System.currentTimeMillis()+"-"+fileUri.getLastPathSegment());
        UploadTask uploadtask=fileRef.putFile(fileUri);
        uploadtask.addOnSuccessListener(taskSnapshot ->
                fileRef.getDownloadUrl().addOnSuccessListener(uri->{
                    String downloadUri=uri.toString();
                    editfileurl.setText(downloadUri);
                    Toast.makeText(this, "file uploaded successfully", Toast.LENGTH_SHORT).show();
                })).addOnFailureListener(e->
                Toast.makeText(this, "upload failed"+e.getMessage(), Toast.LENGTH_SHORT).show());
    }

}
