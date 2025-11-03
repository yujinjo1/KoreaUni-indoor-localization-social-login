package com.example.korea

import android.app.Application
import com.kakao.sdk.common.KakaoSdk

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // ✅ 카카오 SDK 초기화 (네이티브 앱 키 입력)
        KakaoSdk.init(this, "9a46ffdb7c4630df2fa5a39d3aaa3d6b")
    }
}
