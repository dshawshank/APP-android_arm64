package com.epai.oblender;

import android.Manifest;
import android.annotation.SuppressLint;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.epai.oblfiles.InstallOBLFiles;

public class StartupActivity extends AppCompatActivity {
    private String stringHomePath="";
    private String stringConfigPath="";
    private final int mIntRequrestIDInternet=1001;
    private final int mIntTimerDelay=1500;
    private enum MSG_ID{
        MSG_ID_INTERNETPERMISSION,
        MSG_ID_COPYFILE,
        MSG_ID_STARTACTIVITY
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScreenUtils.fullScreen(getWindow());

        setContentView(R.layout.activity_startup);

        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mHandler.sendEmptyMessage(MSG_ID.MSG_ID_INTERNETPERMISSION.ordinal());
            }
        }, mIntTimerDelay);
    }

    private final Handler mHandler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(@NonNull Message msg) {
            if(msg.what==MSG_ID.MSG_ID_INTERNETPERMISSION.ordinal()){
                if (ContextCompat.checkSelfPermission(StartupActivity.this, Manifest.permission.INTERNET) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(StartupActivity.this, new String[]{Manifest.permission.INTERNET}, mIntRequrestIDInternet);
                } else {
                    mHandler.sendEmptyMessage(MSG_ID.MSG_ID_COPYFILE.ordinal());
                }
            }else if (msg.what == MSG_ID.MSG_ID_COPYFILE.ordinal()) {
                //  复制文件 (uses scoped storage via getExternalFilesDir, no special permission needed)
                Intent currentitent = getIntent();
                String action = currentitent.getAction();
                if (!Intent.ACTION_SEND.equals(action)) {
                    InstallOBLFiles installOBLFiles = new InstallOBLFiles();
                    InstallOBLFiles.OBLFilePath oblFilePath=installOBLFiles.installOBLFiles(StartupActivity.this);
                    stringHomePath=oblFilePath.mStringHomePath;
                    stringConfigPath=oblFilePath.mStringConfigPath;
                }
                mHandler.sendEmptyMessage(MSG_ID.MSG_ID_STARTACTIVITY.ordinal());
            } else if (msg.what == MSG_ID.MSG_ID_STARTACTIVITY.ordinal()) {
                //  打开建模页面
                Intent intent = new Intent(StartupActivity.this, OBLNativeActivity.class);
                intent.putExtra("HomePath",stringHomePath);
                intent.putExtra("ConfigPath",stringConfigPath);
                startActivity(intent);
                StartupActivity.this.finish();
            }
            return false;
        }
    });

    //  Scoped storage via getExternalFilesDir() needs no special permission on Android 10+.
    //  WRITE_EXTERNAL_STORAGE is granted at install time for minSdk 28 (pre-Android 10).
    private boolean checkWriteExternalFilePermission() {
        return true;
    }

    //  获取权限结果
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (mIntRequrestIDInternet==requestCode){
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mHandler.sendEmptyMessage(MSG_ID.MSG_ID_COPYFILE.ordinal());
                }
            },mIntTimerDelay);
        }
    }

    //  强制退出APP
    private void exitApp() {
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
        super.onBackPressed();
    }
}