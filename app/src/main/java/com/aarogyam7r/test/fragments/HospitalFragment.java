package com.aarogyam7r.test.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;

import com.aarogyam7r.test.activities.AddHospital;
import com.aarogyam7r.test.R;
import com.aarogyam7r.test.adapters.HospitalListAdapter;
import com.aarogyam7r.test.databinding.FragmentHospitalBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.UserDetails;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.paperdb.Paper;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HospitalFragment extends Fragment {

    private FragmentHospitalBinding binding;
    JSONArray finalJsonArray = new JSONArray();
    ArrayAdapter<String> stateListAdapter, districtListAdapter;
    ArrayList<String> stateNameList = new ArrayList<>(), stateIdList = new ArrayList<>();
    ArrayList<String> districtNameList = new ArrayList<>(), districtIdList = new ArrayList<>();
    Boolean isStateSelected = false, isDistrictSelected = false;
    String selectedState = "", selectedDistrict = "";
    int selectedStatePosition = -1;
    int totalHospitals = 0;

    @Override
    public void onPause() {
        super.onPause();
        binding.searchEditTxt.clearFocus();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHospitalBinding.inflate(getLayoutInflater(), container, false);

        if (isAdded()) {
            Paper.init(getActivity());
            loadingVisible();
            stateDataGet();
            binding.districtEditTxtLayout.setEnabled(false);
            allHospitalDataGet();

            binding.stateEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    isStateSelected = true;
                    isDistrictSelected = false;
                    loadingVisible();
                    binding.districtEditTxt.setText("");
                    String selection = (String) adapterView.getItemAtPosition(i);
                    selectedStatePosition = i;
                    selectedState = selection;
                    districtDataGet(stateIdList.get(stateNameList.indexOf(selection)));
                    binding.closeBtn.setVisibility(View.VISIBLE);
                    binding.searchEditTxt.setText("");
                }
            });

            binding.districtEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    isDistrictSelected = true;
                    loadingVisible();
                    String selection = (String) adapterView.getItemAtPosition(i);
                    selectedDistrict = selection;
                    districtHospitalDataGet();
                    binding.closeBtn.setVisibility(View.VISIBLE);
                    binding.searchEditTxt.setText("");
                }
            });

            binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
                @Override
                public void onRefresh() {
                    refreshData();
                }
            });

            binding.addBtn.setOnClickListener(v ->{
                if (Paper.book().contains("HospitalAdd")) {
                    MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getActivity());
                    builder.setTitle("Continue last form")
                            .setMessage("Continue editing last form you created or start new form");

                    View customButtonView = LayoutInflater.from(getActivity()).inflate(R.layout.back_dialog_btn_design, null);
                    Button noBtn = customButtonView.findViewById(R.id.noBtn);
                    Button yesBtn = customButtonView.findViewById(R.id.yesBtn);

                    yesBtn.setText("Continue Editing");
                    noBtn.setText("Start New");

                    builder.setView(customButtonView);
                    AlertDialog dialog = builder.show();

                    yesBtn.setOnClickListener(v2 ->{
                        dialog.dismiss();
                        startActivity(new Intent(getActivity(), AddHospital.class).putExtra("which", "Continue"));
                    });

                    noBtn.setOnClickListener(v2 ->{
                        dialog.dismiss();
                        Paper.book().delete("HospitalAdd");
                        startActivity(new Intent(getActivity(), AddHospital.class).putExtra("which", "New"));
                    });
                } else {
                    startActivity(new Intent(getActivity(), AddHospital.class).putExtra("which", "New"));
                }
            });

            binding.closeBtn.setOnClickListener(v ->{
                binding.closeBtn.setVisibility(View.INVISIBLE);
                selectedState = "";
                selectedDistrict = "";
                isDistrictSelected = false;
                isStateSelected = false;
                binding.stateEditTxt.setText("");
                binding.districtEditTxt.setText("");
                binding.districtEditTxtLayout.setEnabled(false);
                loadingVisible();
                allHospitalDataGet();
            });

            binding.searchEditTxtLayout.setEndIconVisible(false);

            binding.searchEditTxt.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    binding.searchEditTxtLayout.setEndIconVisible(!binding.searchEditTxt.getText().toString().equals(""));
                    if (binding.searchEditTxt.getText().toString().trim().equals("")) {
                        if (finalJsonArray.length() == 0) {
                            noDataFoundVisible();
                            binding.dataCountTxtView.setText(String.format("Showing %s/%s", finalJsonArray.length(), totalHospitals));
                        } else {
                            LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                            HospitalListAdapter hospitalListAdapter = new HospitalListAdapter(getActivity(), finalJsonArray);
                            binding.dataCountTxtView.setText(String.format("Showing %s/%s", finalJsonArray.length(), totalHospitals));
                            binding.hospitalRecyclerView.setLayoutManager(layoutManager);
                            binding.hospitalRecyclerView.setAdapter(hospitalListAdapter);
                            mainLayoutVisible();

                        }
                    } else {
                        searchContent(binding.searchEditTxt.getText().toString().trim());
                    }
                }

                @Override
                public void afterTextChanged(Editable editable) {

                }
            });

            binding.searchEditTxtLayout.setEndIconOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    binding.searchEditTxt.setText("");
                }
            });
        }

        return binding.getRoot();
    }

    public void refreshData() {
        if (isAdded()) {
            binding.searchEditTxt.setText("");
            if (selectedState.equals("") && selectedDistrict.equals("")) {
                allHospitalDataGet();
            } else if (selectedDistrict.equals("")) {
                stateHospitalDataGet();
            } else {
                districtHospitalDataGet();
            }
        }
    }

    private void searchContent(String query) {
        ArrayList<Integer> searchResults = new ArrayList<>();

        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                JSONArray searchedJsonArray = new JSONArray();
                for (int i = 0; i < finalJsonArray.length(); i++) {
                    try {
                        JSONObject jsonObject = finalJsonArray.getJSONObject(i);
                        if ((jsonObject.getString("entity_name") + " " + jsonObject.getString("pincode") + " " + jsonObject.getString("uid")).toLowerCase().contains(query.toLowerCase())) {
                            searchedJsonArray.put(jsonObject);
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        binding.dataCountTxtView.setText(String.format("Showing %s/%s", searchedJsonArray.length(), totalHospitals));
                        if (searchedJsonArray.length() == 0) {
                            noDataFoundVisible();
                        } else {
                            LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                            HospitalListAdapter hospitalListAdapter = new HospitalListAdapter(getActivity(), searchedJsonArray);
                            binding.hospitalRecyclerView.setLayoutManager(layoutManager);
                            binding.hospitalRecyclerView.setAdapter(hospitalListAdapter);
                            mainLayoutVisible();
                        }
                    }
                });
            }
        });
    }

    private void stateHospitalDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("token", UserDetails.getUserToken(getActivity()));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getHospitalData + "?token=" + UserDetails.getUserToken(getActivity()) + "&state=" + selectedState)
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    binding.refreshLayout.setRefreshing(false);
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("failed")) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    try {
                                        errorVisible(jsonObject.getString("message"));
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            JSONArray jsonArray = jsonObject.getJSONArray("data");
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        finalJsonArray = jsonArray;
                                        binding.dataCountTxtView.setText(String.format("Showing %s/%s", finalJsonArray.length(), totalHospitals));
                                        if (finalJsonArray.length() == 0) {
                                            mainRelativeVisible();
                                            noDataFoundVisible();
                                        } else {
                                            LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                                            HospitalListAdapter hospitalListAdapter = new HospitalListAdapter(getActivity(), finalJsonArray);
                                            binding.hospitalRecyclerView.setLayoutManager(layoutManager);
                                            binding.hospitalRecyclerView.setAdapter(hospitalListAdapter);
                                            mainRelativeVisible();
                                            mainLayoutVisible();
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    } else {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                errorVisible("Something went wrong, try again");
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void districtHospitalDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("token", UserDetails.getUserToken(getActivity()));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getHospitalData + "?token=" + UserDetails.getUserToken(getActivity()) + "&state=" + selectedState + "&district=" + selectedDistrict)
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    binding.refreshLayout.setRefreshing(false);
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("failed")) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    try {
                                        errorVisible(jsonObject.getString("message"));
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            JSONArray jsonArray = jsonObject.getJSONArray("data");
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        finalJsonArray = jsonArray;
                                        binding.dataCountTxtView.setText(String.format("Showing %s/%s", finalJsonArray.length(), totalHospitals));
                                        if (finalJsonArray.length() == 0) {
                                            mainRelativeVisible();
                                            noDataFoundVisible();
                                        } else {
                                            LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                                            HospitalListAdapter hospitalListAdapter = new HospitalListAdapter(getActivity(), finalJsonArray);
                                            binding.hospitalRecyclerView.setLayoutManager(layoutManager);
                                            binding.hospitalRecyclerView.setAdapter(hospitalListAdapter);
                                            mainRelativeVisible();
                                            mainLayoutVisible();
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    } else {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                errorVisible("Something went wrong, try again");
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void allHospitalDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("token", UserDetails.getUserToken(getActivity()));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getHospitalData + "?token=" + UserDetails.getUserToken(getActivity()))
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    binding.refreshLayout.setRefreshing(false);
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("failed")) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    try {
                                        String status = jsonObject.getString("message");
                                        if (status.contains("Pending") || status.contains("Unverified")) {
                                            pendingScreenVisible();
                                        } else if (status.contains("Incomplete") || status.contains("Rejected")) {
                                            updateProfileVisible();
                                        } else {
                                            errorVisible(jsonObject.getString("message"));
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
//                                    try {
//                                        String status = jsonObject.getString("message");
//                                        if (status.contains("Pending")) {
//                                            pendingScreenVisible();
//                                        } else if (status.contains("Unverified") || status.contains("Rejected")) {
//                                            updateProfileVisible();
//                                        } else {
//                                            errorVisible(jsonObject.getString("message"));
//                                        }
//                                    } catch (JSONException e) {
//                                        throw new RuntimeException(e);
//                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            JSONArray jsonArray = jsonObject.getJSONArray("data");
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        finalJsonArray = jsonArray;
                                        totalHospitals = finalJsonArray.length();
                                        binding.dataCountTxtView.setText(String.format("Showing %s/%s", finalJsonArray.length(), totalHospitals));
                                        if (finalJsonArray.length() == 0) {
                                            mainRelativeVisible();
                                            noDataFoundVisible();
                                        } else {
                                            LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                                            HospitalListAdapter hospitalListAdapter = new HospitalListAdapter(getActivity(), finalJsonArray);
                                            binding.hospitalRecyclerView.setLayoutManager(layoutManager);
                                            binding.hospitalRecyclerView.setAdapter(hospitalListAdapter);
                                            mainRelativeVisible();
                                            mainLayoutVisible();
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    } else {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    errorVisible("Something went wrong, try again");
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

    private void stateDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(getActivity()));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getStateData)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(getActivity(), "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            stateIdList.clear();
                            stateNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                stateIdList.add(jsonObject1.getString("_id"));
                                stateNameList.add(jsonObject1.getString("name"));
                            }
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    stateListAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, stateNameList);
                                    String[] state = stateNameList.toArray(new String[0]);
                                    binding.stateEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.stateEditTxt.setSimpleItems(state);
                                }
                            });
                        }
                    } else {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(getActivity(), "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void districtDataGet(String stateId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(getActivity()));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(Const.getDistrictData + "&refId=" + stateId)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                okhttp3.Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    mainLayoutVisible();
                                    Toast.makeText(getActivity(), "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            districtIdList.clear();
                            districtNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                districtIdList.add(jsonObject1.getString("_id"));
                                districtNameList.add(jsonObject1.getString("name"));
                            }

                            Collections.sort(districtNameList, new Comparator<String>() {
                                @Override
                                public int compare(String s1, String s2) {
                                    return s1.compareToIgnoreCase(s2);
                                }
                            });

                            getActivity(). runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.districtEditTxtLayout.setEnabled(true);
                                    districtListAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, districtNameList);
                                    String[] district = districtNameList.toArray(new String[0]);
                                    binding.districtEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.districtEditTxt.setSimpleItems(district);

                                    if (districtIdList.isEmpty()) {
                                        binding.districtEditTxt.setText("No Data Found");
                                        binding.districtEditTxtLayout.setEnabled(false);
                                    }
                                    stateHospitalDataGet();
                                }
                            });
                        }
                    } else {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                mainLayoutVisible();
                                Toast.makeText(getActivity(), "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void mainRelativeVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.VISIBLE);
        binding.errorLayout.setVisibility(View.GONE);
    }

    private void errorVisible(String s) {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.GONE);
        binding.errorLayout.setVisibility(View.VISIBLE);
        binding.errorTxtView.setText(s);
        binding.errorTxtView.setVisibility(View.VISIBLE);
        binding.updateProfileBtn.setVisibility(View.GONE);
        binding.pendingScreen.setVisibility(View.GONE);
    }

    private void updateProfileVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.GONE);
        binding.errorLayout.setVisibility(View.VISIBLE);
        binding.errorTxtView.setVisibility(View.GONE);
        binding.updateProfileBtn.setVisibility(View.VISIBLE);
        binding.pendingScreen.setVisibility(View.GONE);
    }

    private void pendingScreenVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.GONE);
        binding.errorLayout.setVisibility(View.VISIBLE);
        binding.errorTxtView.setVisibility(View.GONE);
        binding.updateProfileBtn.setVisibility(View.GONE);
        binding.pendingScreen.setVisibility(View.VISIBLE);
    }

    private void loadingVisible() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.hospitalRecyclerView.setVisibility(View.GONE);
        binding.noDataFoundLayout.setVisibility(View.GONE);
    }

    private void mainLayoutVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.hospitalRecyclerView.setVisibility(View.VISIBLE);
        binding.noDataFoundLayout.setVisibility(View.GONE);
    }

    private void noDataFoundVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.hospitalRecyclerView.setVisibility(View.GONE);
        binding.noDataFoundLayout.setVisibility(View.VISIBLE);
    }
}