package com.example.philocv.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.philocv.ui.history.HistoryFragment
import com.example.philocv.ui.home.HomeFragment
import com.example.philocv.ui.summary.SummaryFragment

/**
 * ViewPager2 에 연결되는 어댑터. 홈/기록/요약 3개의 프래그먼트를 페이지로 제공.
 *
 * [이론] ViewPager2 + FragmentStateAdapter (수업 8주차 - 11-5 뷰 페이저2)
 *  - 프래그먼트로 화면을 구성했으므로 FragmentStateAdapter 를 상속.
 *  - getItemCount() 로 페이지 수, createFragment(position) 로 각 페이지의 프래그먼트를 반환.
 */
class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> HomeFragment()
        1 -> HistoryFragment()
        else -> SummaryFragment()
    }
}
