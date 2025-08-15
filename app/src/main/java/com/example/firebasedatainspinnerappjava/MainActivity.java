package com.example.firebasedatainspinnerappjava;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.firebasedatainspinnerappjava.databinding.ActivityMainBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    //View Binding obj of this Activity/class
    ActivityMainBinding binding;

    //Database reference
    DatabaseReference databaseReference;

    //ArrayList for storing the data
    ArrayList<String> arrayList;
    //ArrayAdapter for act as a bridge b/t Spinner-ArrayList data and single layout design
    ArrayAdapter<String> arrayAdapter;
    //ValueEventListener for listening the valur/data of particular database node
    ValueEventListener valueEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        //inflating corresponding XML layout
        binding = ActivityMainBinding.inflate(getLayoutInflater());

        //Attaching XML root
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // getting firebase realtime database main root and attaching our custom data root inside it
        databaseReference = FirebaseDatabase.getInstance().getReference("SpinnerData");


       binding.sendDataBtn.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {

               //calling insertData() method
               insertData();
           }
       });

       //initiate ArrayList
       arrayList = new ArrayList<>();
       //initiate ArrayAdapter and passing req. parameters
       arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,arrayList);
       //setting adapter to spinner
       binding.spinner.setAdapter(arrayAdapter);

       //calling fetchDataInSpinner(); method
       fetchDataInSpinner();
    }

    private void fetchDataInSpinner() {

        //listening values/data of this databaseReference node
        valueEventListener = databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                //iterate loop for this particular node
                for (DataSnapshot dataSnapshot : snapshot.getChildren()){

                    //getting and adding node value/data in arrayList
                    arrayList.add(Objects.requireNonNull(dataSnapshot.getValue()).toString());

                    //notifying arrayAdapter each time
                    arrayAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, error.getDetails(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void insertData() {

        //getting input data from Edit text of XML Layout
        String inputData = binding.inputEd.getText().toString().trim();

        //inserting data/value in this database root
        databaseReference.push().setValue(inputData)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                        //checking is task successfully or not
                        if (task.isSuccessful()){

                            //notify firebase operation via Toast message
                            Toast.makeText(MainActivity.this, "Input data save successfully", Toast.LENGTH_SHORT).show();

                            //again for next input, we blank the EditText
                            binding.inputEd.setText("");

                            //clearing list for delete recent data inside it
                            arrayList.clear();

                            //calling fetchDataInSpinner(); method
                            fetchDataInSpinner();

                            //notifying arrayAdapter
                            arrayAdapter.notifyDataSetChanged();
                        }else {
                            //showing error in toast message
                            Toast.makeText(MainActivity.this,""+task.getException(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });

    }
}