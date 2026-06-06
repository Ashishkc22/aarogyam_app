package com.aarogyam7r.test.activities;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.activities.location.LocationSetActivity;
import com.aarogyam7r.test.activities.tl_mode.ActTLHome;
import com.aarogyam7r.test.adapters.ViewPagerAdapter;
import com.aarogyam7r.test.adapters.common.FragmentViewPagerAdapter;
import com.aarogyam7r.test.databinding.ActivityHomeBinding;
import com.aarogyam7r.test.fragments.CardFragment;
import com.aarogyam7r.test.fragments.HospitalFragment;
import com.aarogyam7r.test.fragments.leaderboard.FragmentLeaderboard;
import com.aarogyam7r.test.fragments.leaderboard.FragmentMyTeamLeaderboard;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.UserDetails;
import com.aarogyam7r.test.models.user.User;
import com.aarogyam7r.test.models.user.UserData;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.aarogyam7r.test.utils.Constants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import io.paperdb.Paper;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@AndroidEntryPoint
public class Home extends BaseActivity {

    private ActivityHomeBinding binding;
    public String telegramLink = "", whatsappLink = "", youtubeLink = "", contactUs = "", feName = "";
    public String feId = "", status = "";
    FragmentViewPagerAdapter viewPagerAdapter;
    public FragmentLeaderboard leaderBoardFragment;
    public CardFragment cardFragment;
    public HospitalFragment hospitalFragment;
    public ActTLHome tlHomeFragment;
    private AlertDialog profileNotVerifiedAlertDialog;

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            showBackPressDialog();
        }
    }

    private void showBackPressDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(Home.this);
        builder.setTitle("Are you sure?")
                .setMessage("Are you sure you want to exit the app?");

        View customButtonView = LayoutInflater.from(Home.this).inflate(R.layout.back_dialog_btn_design, null);
        Button noBtn = customButtonView.findViewById(R.id.noBtn);
        Button yesBtn = customButtonView.findViewById(R.id.yesBtn);

        noBtn.setText("No");
        yesBtn.setText("Yes");

        builder.setView(customButtonView);
        AlertDialog dialog = builder.show();

        yesBtn.setOnClickListener(v2 -> {
            dialog.dismiss();
            finish();
        });

        noBtn.setOnClickListener(v2 -> {
            dialog.dismiss();
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

        enableViewPagerScrolling();

        System.out.println(UserDetails.getUserToken());

        leaderBoardFragment = new FragmentLeaderboard();
        cardFragment = new CardFragment();
        hospitalFragment = new HospitalFragment();
        tlHomeFragment = new ActTLHome();

        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        connectivityManager.registerDefaultNetworkCallback(networkCallback);

        View header = binding.sideBar.getHeaderView(0);

        ImageView refreshBtn = header.findViewById(R.id.refreshBtn);

        refreshBtn.setOnClickListener(v -> {
            Common.showLoading(this);
            userSideBarDataCall();
            leaderBoardFragment.refreshData();
            cardFragment.refreshCardsData();
            hospitalFragment.refreshData();
        });

        linksDataCall();
        userSideBarDataCall();

        FragmentViewPagerAdapter viewPagerAdapter = new FragmentViewPagerAdapter(getSupportFragmentManager(), getLifecycle());

        viewPagerAdapter.addFragment(leaderBoardFragment, getString(R.string.leader_board));
        viewPagerAdapter.addFragment(cardFragment, getString(R.string.card));
        viewPagerAdapter.addFragment(hospitalFragment, getString(R.string.hospital));

        binding.viewPager.setAdapter(viewPagerAdapter);

        binding.viewPager.setOffscreenPageLimit(3);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {

            @Override
            public void onPageSelected(int position) {
                Common.hideKeyboardFrom(Home.this, binding.viewPager);
            }
        });
        setTabMediator();

        binding.sideBar.setItemIconTintList(null);

        binding.sideBarOpenBtn.setOnClickListener(v -> {
            binding.drawerLayout.openDrawer(GravityCompat.START);
        });

        binding.searchBtn.setOnClickListener(view -> Common.searchCards(Home.this, "query"));

        String version = "2.0";

//        binding.versionTxtView.setText("Version: " + version);
        binding.homeVersionTxtView.setText("v" + version);

        binding.btnFacebook.setOnClickListener(v -> {
            Common.openWebsite(Home.this, Constants.FACEBOOK_LINK);
        });

        binding.btnInstagram.setOnClickListener(v -> {
            Common.openWebsite(Home.this, Constants.INSTAGRAM_LINK);
        });

        binding.btnTwitter.setOnClickListener(v -> {
            Common.openWebsite(Home.this, Constants.TWITTER_LINK);
        });

        binding.btnTelegram.setOnClickListener(v -> {
            if (!telegramLink.equals("")) {
                Common.openWebsite(Home.this, telegramLink);
            } else {
                Toast.makeText(Home.this, "Wait for link to load", Toast.LENGTH_SHORT).show();
            }
        });

        binding.sideBar.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.myIdCard_item:
                        if (status.equals("Verified")) {
                            startActivity(new Intent(Home.this, IdCardView.class));
                        } else {
                            Toast.makeText(Home.this, "Please update and verify your profile to access this screen", Toast.LENGTH_LONG).show();
                        }
                        break;
                    case R.id.updateProfile_item:
                        if (status.equals("Verification Pending")) {
                            startActivity(new Intent(Home.this, UpdateProfile.class).putExtra("which", "pending"));
                        } else if (status.equals("Verified")) {
                            Toast.makeText(Home.this, "Profile is verified", Toast.LENGTH_SHORT).show();
                        } else {
                            startActivityForResult(new Intent(Home.this, UpdateProfile.class).putExtra("which", "new"), 400);
                        }
                        break;
                    case R.id.permanentLocation_item:
                        startActivity(new Intent(Home.this, LocationSetActivity.class));
                        break;
                    case R.id.updateReceivedStatus_item:
                        startActivity(ScannedBarcodeActivity.Companion.getIntent(Home.this, ScannedBarcodeActivity.ScannerType.RECEIVED_STATUS));
                        break;
                    case R.id.videos_item:
                        if (!youtubeLink.equals("")) {
                            Common.openWebsite(Home.this, youtubeLink);
                        } else {
                            Toast.makeText(Home.this, "Wait for link to load", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case R.id.callSupport_item:
                        if (!contactUs.equals("")) {
                            Common.callNumber(Home.this, contactUs);
                        } else {
                            Toast.makeText(Home.this, "Wait for number to load", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case R.id.whatsapp_item:
                        if (!whatsappLink.equals("")) {
                            Common.openWebsite(Home.this, whatsappLink);
                        } else {
                            Toast.makeText(Home.this, "Wait for link to load", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case R.id.update_app_item:
                        Common.openWebsite(Home.this, Constants.APP_UPDATE_LINK);
                        break;
                    case R.id.logout_item:
                        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(Home.this);
                        builder.setTitle("सावधान ⚠")
                                .setMessage("INCOMPLETE कार्ड्स डिलीट हो सकते हैं");

                        View customButtonView = LayoutInflater.from(Home.this).inflate(R.layout.back_dialog_btn_design, null);
                        Button noBtn = customButtonView.findViewById(R.id.noBtn);
                        Button yesBtn = customButtonView.findViewById(R.id.yesBtn);

                        noBtn.setText("Close");
                        yesBtn.setText("Logout");

                        builder.setView(customButtonView);
                        AlertDialog dialog = builder.show();

                        yesBtn.setOnClickListener(v2 -> {
                            dialog.dismiss();
                            UserDetails.logoutUser(Home.this);
                            startActivity(new Intent(Home.this, Login.class));
                            finishAffinity();
                        });

                        noBtn.setOnClickListener(v2 -> {
                            dialog.dismiss();
                        });
                        break;
                }
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                return false;
            }
        });
    }

    private void setTabMediator() {
        List<String> tabTitles = Arrays.asList(
                getString(R.string.leader_board),
                getString(R.string.card),
                getString(R.string.hospital)
        );

        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    if (position < 3) {
                        tab.setText(tabTitles.get(position));
                    }
                }
        ).attach();

        if (binding.tabLayout.getTabCount() > 3) {
            for (int i = binding.tabLayout.getTabCount() - 1; i >= 3; i--) {
                binding.tabLayout.removeTabAt(i);
            }
        }
    }

    public void openUpdateProfile() {
        if (status.equals("Verification Pending")) {
            startActivity(new Intent(Home.this, UpdateProfile.class).putExtra("which", "pending"));
        } else if (status.equals("Verified")) {
            Toast.makeText(Home.this, "Profile is verified", Toast.LENGTH_SHORT).show();
        } else {
            startActivityForResult(new Intent(Home.this, UpdateProfile.class).putExtra("which", "new"), 400);
        }
    }

    ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(@NonNull Network network) {
            linksDataCall();
            userSideBarDataCall();

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    binding.noInternetLayout.setVisibility(View.GONE);
                    cardFragment.refreshCardsData();
                    leaderBoardFragment.refreshData();
                    hospitalFragment.refreshData();

//                    if (binding.viewPager.getAdapter() == null) {
//                        viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager());
//
//                        viewPagerAdapter.add(leaderBoardFragment, getString(R.string.leader_board));
//                        viewPagerAdapter.add(new CardFragment(), getString(R.string.card));
//                        viewPagerAdapter.add(new HospitalFragment(), getString(R.string.hospital));
//
//                        binding.viewPager.setAdapter(viewPagerAdapter);
//                        binding.tabLayout.setupWithViewPager(binding.viewPager);
//                        binding.viewPager.setCurrentItem(1);
//                        binding.viewPager.setOffscreenPageLimit(3);
//                    }
                }
            });
        }

        @Override
        public void onLost(@NonNull Network network) {
            Common.closeLoading();
            runOnUiThread(() -> binding.noInternetLayout.setVisibility(View.VISIBLE));
        }
    };

    public void disableViewPagerScrolling() {
        binding.viewPager.setUserInputEnabled(false);
    }

    public void enableViewPagerScrolling() {
        binding.viewPager.setUserInputEnabled(true);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 400 && resultCode == 200) {
            status = "Unverified";

            System.out.println(profileNotVerifiedAlertDialog);
            if (profileNotVerifiedAlertDialog != null && profileNotVerifiedAlertDialog.isShowing()) {
                System.out.println("dismiss");
                profileNotVerifiedAlertDialog.dismiss();
            }

            UserDetails.status = status;
            View header = binding.sideBar.getHeaderView(0);
            TextView verifiedOrNotTxtView = header.findViewById(R.id.verifiedOrNotTxtView);
            verifiedOrNotTxtView.setText(status);
            verifiedOrNotTxtView.setTextColor(getResources().getColor(R.color.transparent_yellow));

            feLayout();
        }
    }

    private void feLayout() {
        viewPagerAdapter = new FragmentViewPagerAdapter(getSupportFragmentManager(), getLifecycle());

        viewPagerAdapter.addFragment(leaderBoardFragment, getString(R.string.leader_board));
        viewPagerAdapter.addFragment(new CardFragment(), getString(R.string.card));
        viewPagerAdapter.addFragment(new HospitalFragment(), getString(R.string.hospital));

        binding.viewPager.setAdapter(viewPagerAdapter);
        setTabMediator();
        binding.viewPager.setOffscreenPageLimit(3);
        binding.viewPager.setCurrentItem(1);

        binding.tabLayout.setVisibility(View.VISIBLE);
    }

    private void tlLayout() {
        viewPagerAdapter = new FragmentViewPagerAdapter(getSupportFragmentManager(), getLifecycle());

        viewPagerAdapter.addFragment(tlHomeFragment, "TlHomeFragment");

        binding.viewPager.setAdapter(viewPagerAdapter);

        binding.tabLayout.setVisibility(View.GONE);
    }

    private void linksDataCall() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("token", UserDetails.getUserToken(Home.this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getSettingsData + "?token=" + UserDetails.getUserToken(Home.this))
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        telegramLink = jsonObject.getJSONObject("data").getString("tele_gram");
                                        whatsappLink = jsonObject.getJSONObject("data").getString("whatsapp");
                                        youtubeLink = jsonObject.getJSONObject("data").getString("youtube");
                                        contactUs = jsonObject.getJSONObject("data").getString("contact_us");
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void userSideBarDataCall() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("token", UserDetails.getUserToken(Home.this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getUserData + "?token=" + UserDetails.getUserToken(Home.this))
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        String responseString = response1.body().string();
                        JSONObject jsonObject = new JSONObject(responseString);

                        User user = new Gson().fromJson(responseString, UserData.class).getData();
                        if (jsonObject.getString("status").equals("failed")) {
                            Common.closeLoading();
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        View header = binding.sideBar.getHeaderView(0);

                                        TextView feNameTxtView = header.findViewById(R.id.feNameTxtView);
                                        TextView tvDesignation = header.findViewById(R.id.tvDesignation);
                                        TextView tlNameTxtView = header.findViewById(R.id.tlNameTxtView);
                                        TextView tlIdTxtView = header.findViewById(R.id.tlIdTxtView);
                                        TextView mobileNoTxtView = header.findViewById(R.id.mobileNoTxtView);
                                        TextView locationTxtView = header.findViewById(R.id.locationTxtView);
                                        TextView verifiedOrNotTxtView = header.findViewById(R.id.verifiedOrNotTxtView);
                                        MaterialSwitch btnSwitchToTLMode = header.findViewById(R.id.btnSwitchToTLMode);

                                        String state = "", district = "", janpad = "", gram = "", tehsil = "", pincode = "", mapLink = "", villOrCity = "";

                                        if (jsonObject.getJSONObject("data").has("current_state")) {
                                            state = jsonObject.getJSONObject("data").getString("current_state");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_district")) {
                                            district = jsonObject.getJSONObject("data").getString("current_district");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_janpad")) {
                                            janpad = jsonObject.getJSONObject("data").getString("current_janpad");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_gram_panchayat")) {
                                            gram = jsonObject.getJSONObject("data").getString("current_gram_panchayat");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_tehsil")) {
                                            tehsil = jsonObject.getJSONObject("data").getString("current_tehsil");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_pincode")) {
                                            pincode = jsonObject.getJSONObject("data").getString("current_pincode");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_maplink")) {
                                            mapLink = jsonObject.getJSONObject("data").getString("current_maplink");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_location_type")) {
                                            villOrCity = jsonObject.getJSONObject("data").getString("current_location_type");
                                        }

                                        Paper.book().write("villOrCity", villOrCity);
                                        Paper.book().write("mapLink", mapLink);
                                        Paper.book().write("pincode", pincode);
                                        Paper.book().write("tehsil", tehsil);
                                        Paper.book().write("gram", gram);
                                        Paper.book().write("janpad", janpad);
                                        Paper.book().write("district", district);
                                        Paper.book().write("state", state);

                                        feId = jsonObject.getJSONObject("data").optString("uid");
                                        feName = jsonObject.getJSONObject("data").optString("name");

                                        String role = jsonObject.getJSONObject("data").optString("role");

                                        feNameTxtView.setText("Name: " + feName);
                                        if (role.equalsIgnoreCase("tl")) {
                                            UserDetails.setIsUserTL(true);

                                            tvDesignation.setText("Designation: TL (" + jsonObject.getJSONObject("data").optString("tl_id") + ")");
                                            tlNameTxtView.setVisibility(View.GONE);
                                            btnSwitchToTLMode.setVisibility(View.VISIBLE);

                                            btnSwitchToTLMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                                                if (isChecked) {
                                                    tlLayout();
                                                } else {
                                                    feLayout();
                                                }
                                                binding.drawerLayout.closeDrawer(GravityCompat.START);
                                            });

                                            btnSwitchToTLMode.setEnabled(true);
                                        } else {
                                            UserDetails.setIsUserTL(false);

                                            tvDesignation.setText("Designation: FE (" + feId + ")");
                                            tlNameTxtView.setText("TL Name: " + jsonObject.getJSONObject("data").optString("team_leader_name"));
                                            btnSwitchToTLMode.setVisibility(View.GONE);
                                        }

                                        tlIdTxtView.setText("TL ID: " + jsonObject.getJSONObject("data").optString("team_leader_id"));
                                        mobileNoTxtView.setText(jsonObject.getJSONObject("data").optString("phone"));
                                        if (!jsonObject.getJSONObject("data").optString("district").equals("")) {
                                            locationTxtView.setText(jsonObject.getJSONObject("data").optString("district") + ", " + jsonObject.getJSONObject("data").optString("state"));
                                        } else {
                                            locationTxtView.setText("Not Set");
                                        }

                                        Paper.book().write("name", feName);
                                        Paper.book().write("phone_number", jsonObject.getJSONObject("data").optString("phone"));
                                        Paper.book().write("tl_id", feId);

                                        String firstName = feName;

                                        if (feName != null && !feName.trim().isEmpty()) {
                                            String[] parts = feName.trim().split("\\s+");
                                            if (parts.length > 0) {
                                                firstName = parts[0];
                                            }
                                        }

                                        binding.tvHeaderTitle.setText(firstName);

                                        status = jsonObject.getJSONObject("data").optString("status");
                                        UserDetails.status = status;
                                        verifiedOrNotTxtView.setText(jsonObject.getJSONObject("data").optString("status"));

                                        System.out.println("Status: " + status);
                                        System.out.println(jsonObject);

                                        if (status.equals("Verified")) {
                                            verifiedOrNotTxtView.setTextColor(getResources().getColor(R.color.green));
                                        } else if (status.equals("Incomplete")) {
                                            verifiedOrNotTxtView.setTextColor(getResources().getColor(R.color.red));

                                            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(Home.this);
                                            builder.setTitle("Incomplete Profile")
                                                    .setMessage("To Complete profile, Submit Your Basic Details & Upload ID Proof, Passport Photo, Upi QR code...")
                                                    .setCancelable(false);

                                            View customButtonView = LayoutInflater.from(Home.this).inflate(R.layout.back_dialog_btn_design, null);
                                            Button noBtn = customButtonView.findViewById(R.id.noBtn);
                                            Button yesBtn = customButtonView.findViewById(R.id.yesBtn);

                                            noBtn.setText("Ok");
                                            noBtn.setVisibility(View.GONE);
                                            yesBtn.setText("Update Profile");

                                            builder.setView(customButtonView);
                                            if (profileNotVerifiedAlertDialog != null && profileNotVerifiedAlertDialog.isShowing()) {
                                                profileNotVerifiedAlertDialog.dismiss();
                                            }
                                            profileNotVerifiedAlertDialog = builder.show();

                                            yesBtn.setOnClickListener(v2 -> {
                                                startActivityForResult(new Intent(Home.this, UpdateProfile.class).putExtra("which", "new"), 400);
                                            });

                                            noBtn.setOnClickListener(v2 -> {
                                                profileNotVerifiedAlertDialog.dismiss();
                                            });
                                        } else if (status.equals("Rejected")) {
                                            verifiedOrNotTxtView.setTextColor(getResources().getColor(R.color.red));
                                            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(Home.this);
                                            builder.setTitle("Profile Details Rejected")
                                                    .setCancelable(false)
                                                    .setMessage("Your update profile details has been rejected, resubmit you profile details");

                                            View customButtonView = LayoutInflater.from(Home.this).inflate(R.layout.back_dialog_btn_design, null);
                                            Button noBtn = customButtonView.findViewById(R.id.noBtn);
                                            Button yesBtn = customButtonView.findViewById(R.id.yesBtn);

                                            noBtn.setText("Ok");
                                            noBtn.setVisibility(View.GONE);
                                            yesBtn.setText("Update Profile");

                                            builder.setView(customButtonView);
                                            if (profileNotVerifiedAlertDialog != null && profileNotVerifiedAlertDialog.isShowing()) {
                                                profileNotVerifiedAlertDialog.dismiss();
                                            }
                                            profileNotVerifiedAlertDialog = builder.show();

                                            yesBtn.setOnClickListener(v2 -> {
                                                startActivityForResult(new Intent(Home.this, UpdateProfile.class).putExtra("which", "new"), 400);
                                            });

                                            noBtn.setOnClickListener(v2 -> {
                                                profileNotVerifiedAlertDialog.dismiss();
                                            });
                                        } else if (status.equals("Suspended")) {
                                            verifiedOrNotTxtView.setTextColor(getResources().getColor(R.color.red));
                                            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(Home.this);
                                            builder.setTitle("Account Suspended")
                                                    .setMessage("YOUR ACCOUNT IS SUSPENDED.\nContact Your Team Leader.")
                                                    .setCancelable(false);

                                            View customButtonView = LayoutInflater.from(Home.this).inflate(R.layout.back_dialog_btn_design, null);
                                            Button noBtn = customButtonView.findViewById(R.id.noBtn);
                                            Button yesBtn = customButtonView.findViewById(R.id.yesBtn);

                                            noBtn.setVisibility(View.GONE);
                                            yesBtn.setText("Ok");

                                            builder.setView(customButtonView);
                                            AlertDialog dialog = builder.show();

                                            yesBtn.setOnClickListener(v2 -> {
                                                dialog.dismiss();
                                                UserDetails.logoutUser(Home.this);
                                                startActivity(new Intent(Home.this, Login.class));
                                                finishAffinity();
                                            });
                                        } else {
                                            verifiedOrNotTxtView.setTextColor(getResources().getColor(R.color.dark_yellow));
                                        }

                                        binding.sideBar.getMenu()
                                                .findItem(R.id.permanentLocation_item)
                                                .setTitle(String.format("%s, %s Set Location", user.getCurrent_gram().getName(), user.getCurrent_gram_panchayat().getName()));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}