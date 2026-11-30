
package com.example.montraproject

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

// ONBOARDING DATA
data class Slide(
    val image: Int,
    val title: String,
    val desc: String
)

// RECYCLERVIEW ADAPTER
class OnboardingAdapter(private val slides: List<Slide>) :
    RecyclerView.Adapter<OnboardingAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgSlide)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val desc: TextView = view.findViewById(R.id.tvDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_onboarding, parent, false)

        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val slide = slides[position]

        holder.img.setImageResource(slide.image)
        holder.title.text = slide.title
        holder.desc.text = slide.desc
    }

    override fun getItemCount(): Int = slides.size
}

// ONBOARDING ACTIVITY
class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var btnNext: Button
    private lateinit var dotsLayout: LinearLayout

    private val slides = listOf(
        Slide(
            R.drawable.onboarding_screen,
            "Welcome to Montra",
            "Your personal companion for managing your finances."
        ),
        Slide(
            R.drawable.onboarding_screen,
            "Track Your Expenses",
            "Keep track of your spending and manage your money."
        ),
        Slide(
            R.drawable.onboarding_screen,
            "Reach Your Goals",
            "Build better financial habits and achieve your savings goals."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.viewPager)
        btnNext = findViewById(R.id.btnNext)
        dotsLayout = findViewById(R.id.dotsLayout)

        viewPager.adapter = OnboardingAdapter(slides)

        setupDots()
        updateDots(0)

        viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    updateDots(position)

                    btnNext.text =
                        if (position == slides.lastIndex) "Get Started"
                        else "Next"
                }
            }
        )

        btnNext.setOnClickListener {
            if (viewPager.currentItem < slides.lastIndex) {
                viewPager.currentItem++
            } else {
                getSharedPreferences("app_prefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("onboarding_done", true)
                    .apply()

                startActivity(
                    Intent(this, LoginActivity::class.java)
                )
                finish()
            }
        }
    }

    private fun setupDots() {
        dotsLayout.removeAllViews()

        repeat(slides.size) {
            val dot = TextView(this).apply {
                text = "●"
                textSize = 12f
                setPadding(8, 0, 8, 0)
            }

            dotsLayout.addView(dot)
        }
    }

    private fun updateDots(position: Int) {
        for (i in 0 until dotsLayout.childCount) {
            val dot = dotsLayout.getChildAt(i) as TextView

            dot.setTextColor(
                getColor(
                    if (i == position) R.color.red
                    else R.color.dot_inactive
                )
            )
        }
    }
}
