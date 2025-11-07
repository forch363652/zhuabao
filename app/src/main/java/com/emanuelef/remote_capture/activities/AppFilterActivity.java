package com.emanuelef.remote_capture.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.ArraySet;
import androidx.core.view.MenuProvider;
import androidx.preference.PreferenceManager;

import com.emanuelef.remote_capture.Log;
import com.emanuelef.remote_capture.R;
import com.emanuelef.remote_capture.Utils;
import com.emanuelef.remote_capture.fragments.AppsToggles;
import com.emanuelef.remote_capture.model.AppDescriptor;
import com.emanuelef.remote_capture.model.Prefs;

import java.util.List;
import java.util.Set;

public class AppFilterActivity extends BaseActivity implements MenuProvider {
    private static final String TAG = "AppFilterActivity";
    private AppFilterFragment mFragment;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.target_apps);
        setContentView(R.layout.fragment_activity);
        addMenuProvider(this);
        displayBackAction();

        if (savedInstanceState != null)
            mFragment = (AppFilterFragment) getSupportFragmentManager().getFragment(savedInstanceState, "fragment");
        if (mFragment == null)
            mFragment = new AppFilterFragment();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment, mFragment)
                .commit();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0);
        else
            overridePendingTransition(0, 0);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        getSupportFragmentManager().putFragment(outState, "fragment", mFragment);
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.hint_menu, menu);
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.show_hint) {
            Utils.showHelpDialog(this, R.string.target_apps_help);
            return true;
        }

        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if(mFragment.onBackPressed())
            return;

        super.onBackPressed();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
        else
            overridePendingTransition(0, 0);
    }

    public static class AppFilterFragment extends AppsToggles {
        private final Set<String> mSelectedApps = new ArraySet<>();
        private @Nullable SharedPreferences mPrefs;
        private boolean mIsFirstLoad = true;

        @Override
        public void onAttach(@NonNull Context context) {
            super.onAttach(context);
            mPrefs = PreferenceManager.getDefaultSharedPreferences(context);
            assert mPrefs != null;

            mSelectedApps.clear();

            Set<String> saved = Prefs.getStringSet(mPrefs, Prefs.PREF_APP_FILTER);
            if(!saved.isEmpty()) {
                Log.d(TAG, "Loading " + saved.size() + " target apps");
                mSelectedApps.addAll(saved);
                mIsFirstLoad = false; // 如果已有保存的选择，则不是首次加载
            }
        }

        @Override
        public void onDetach() {
            super.onDetach();
            mPrefs = null;
        }

        @Override
        protected Set<String> getCheckedApps() {
            return mSelectedApps;
        }

        @Override
        public void onAppsInfoLoaded(List<AppDescriptor> apps) {
            // 如果是首次加载且之前没有保存的选择，默认选中所有应用
            if(mIsFirstLoad && mSelectedApps.isEmpty() && apps != null && !apps.isEmpty()) {
                Log.d(TAG, "First load: selecting all " + apps.size() + " apps by default");
                
                // 将所有应用的包名添加到选中列表
                for(AppDescriptor app : apps) {
                    mSelectedApps.add(app.getPackageName());
                }
                
                // 保存到 SharedPreferences
                if(mPrefs != null) {
                    mPrefs.edit()
                            .putStringSet(Prefs.PREF_APP_FILTER, mSelectedApps)
                            .apply();
                    Log.d(TAG, "Saved " + mSelectedApps.size() + " apps as default selection");
                }
                
                mIsFirstLoad = false;
            }
            
            // 调用父类方法更新适配器
            super.onAppsInfoLoaded(apps);
        }

        @Override
        public void onAppToggled(AppDescriptor app, boolean checked) {
            String packageName = app.getPackageName();
            if(mSelectedApps.contains(packageName) == checked)
                return; // nothing to do

            if(checked)
                mSelectedApps.add(packageName);
            else
                mSelectedApps.remove(packageName);

            Log.d(TAG, "Saving " + mSelectedApps.size() + " target apps");

            if(mPrefs == null)
                return;

            mPrefs.edit()
                    .putStringSet(Prefs.PREF_APP_FILTER, mSelectedApps)
                    .apply();
        }
    }
}
