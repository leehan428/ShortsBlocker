package com.example.shortsblocker
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val layout = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL; setPadding(32,48,32,32) }
  layout.addView(TextView(this).apply { text="Shorts Blocker"; textSize=26f })
  layout.addView(TextView(this).apply { text="유튜브 공식 앱 위에 쇼츠 영역을 가리는 실험용 필터입니다.\n\n1) 아래 버튼을 눌러 접근성 설정을 엽니다.\n2) 설치된 서비스에서 Shorts Blocker를 켭니다.\n3) 유튜브를 다시 열어 확인합니다.\n\n유튜브 버전에 따라 일부 쇼츠가 가려지지 않을 수 있습니다."; textSize=16f; setPadding(0,24,0,24) })
  layout.addView(Button(this).apply { text="접근성 서비스 설정 열기"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
  setContentView(layout)
 }
}