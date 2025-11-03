package com.example.korea

import android.app.Application
import com.kakao.sdk.common.KakaoSdk

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        KakaoSdk.init(this, "9a46ffdb7c4630df2fa5a39d3aaa3d6b") //Kakao Developers의 네이티브 앱 키 입력
    }
}
