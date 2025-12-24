package com.example.inventra;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.inventra.databinding.ActivityQrscanBinding;
import com.example.inventra.ui.home.HomeFragment;
import com.example.inventra.ui.inventory.InventoryFragment;
import com.example.inventra.ui.register.RegisterFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class QRScan extends AppCompatActivity {

    private ActivityQrscanBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityQrscanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewPager2 viewPager = binding.viewPager;
        BottomNavigationView navView = binding.navView;

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Sync ViewPager -> BottomNav
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                switch (position) {
                    case 0:
                        navView.getMenu().findItem(R.id.navigation_register).setChecked(true);
                        break;
                    case 1:
                        navView.getMenu().findItem(R.id.navigation_home).setChecked(true);
                        break;
                    case 2:
                        navView.getMenu().findItem(R.id.navigation_inventory).setChecked(true);
                        break;
                }
            }
        });

        // Sync BottomNav -> ViewPager
        navView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_register) {
                viewPager.setCurrentItem(0);
                return true;
            } else if (itemId == R.id.navigation_home) {
                viewPager.setCurrentItem(1);
                return true;
            } else if (itemId == R.id.navigation_inventory) {
                viewPager.setCurrentItem(2);
                return true;
            }
            return false;
        });

        // Set default to Home (index 1)
        viewPager.setCurrentItem(1, false);
    }

    private static class ViewPagerAdapter extends FragmentStateAdapter {
        public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new RegisterFragment();
                case 1:
                    return new HomeFragment();
                case 2:
                    return new InventoryFragment();
                default:
                    return new HomeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }

}