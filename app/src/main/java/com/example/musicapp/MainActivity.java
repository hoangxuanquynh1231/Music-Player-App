package com.example.musicapp;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;



public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.main_activity);


        if (savedInstanceState == null) {
            loadFragment(new ListMusicFragment());
        }
    }


    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frame_layout, fragment)
                .commit();
    }

//    private void goToMusicPlay(){
//        if (getIntent().getBooleanExtra("goToMusicPlay", false)){
//            getSupportFragmentManager().beginTransaction()
//                    .replace(R.id.frame_layout, new MusicPlay())
//                    .addToBackStack(null)
//                    .commit();
//        }
//    }

}
