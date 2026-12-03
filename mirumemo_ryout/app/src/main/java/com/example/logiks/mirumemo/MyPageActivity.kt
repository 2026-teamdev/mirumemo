package com.example.logiks.mirumemo

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.RelativeCornerSize
import com.google.android.material.shape.ShapeAppearanceModel
import com.google.android.material.textview.MaterialTextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.core.view.doOnPreDraw

class MyPageActivity : AppCompatActivity() {

    private lateinit var bubbleArea: FrameLayout

    private val bubbles = mutableListOf<View>()
    private val runningAnimations = mutableListOf<Animator>()

    private var screenActive = false

    /*
     * 試作用の表示データ。
     * sizeRatio：ランキングエリアの幅に対する泡の直径。
     * centerXRatio：泡の中心の横位置。
     * topDp：上端からの位置。
     */
    private data class BubbleSpec(
        val titleRes: Int,
        val imageRes: Int,
        val sizeRatio: Float,
        val centerXRatio: Float,
        val topDp: Int
    )

    private val sampleWorks = listOf(
        BubbleSpec(
            R.string.mm_mypage_work_sample_1_text,
            R.drawable.ic_image_placeholder,
            0.43f,
            0.50f,
            12
        ),
        BubbleSpec(
            R.string.mm_mypage_work_sample_2_text,
            R.drawable.ic_image_placeholder,
            0.32f,
            0.22f,
            200
        ),
        BubbleSpec(
            R.string.mm_mypage_work_sample_3_text,
            R.drawable.ic_image_placeholder,
            0.32f,
            0.78f,
            200
        ),
        BubbleSpec(
            R.string.mm_mypage_work_sample_4_text,
            R.drawable.ic_image_placeholder,
            0.25f,
            0.36f,
            365
        ),
        BubbleSpec(
            R.string.mm_mypage_work_sample_5_text,
            R.drawable.ic_image_placeholder,
            0.25f,
            0.68f,
            365
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mypage)

        findViewById<BottomNavigationView>(
            R.id.bottom_nav
        ).selectedItemId = R.id.nav_mypage

        bubbleArea = findViewById(R.id.fl_bubble_area)
        setupWorkList()

        // ランキングエリアの幅が変わったら配置し直す。
        // レイアウト処理の外で泡を作り、配置確定後に動かす。
        bubbleArea.addOnLayoutChangeListener {
                _, left, _, right, _, oldLeft, _, oldRight, _ ->

            val newWidth = right - left
            val oldWidth = oldRight - oldLeft

            if (newWidth > 0 &&
                (bubbles.isEmpty() || newWidth != oldWidth)
            ) {
                bubbleArea.post {
                    if (!isFinishing && !isDestroyed) {
                        buildBubbles()

                        bubbleArea.doOnPreDraw {
                            if (screenActive) {
                                startBubbleAnimations()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        screenActive = true

        if (bubbles.isNotEmpty()) {
            startBubbleAnimations()
        }
    }

    override fun onStop() {
        screenActive = false
        stopBubbleAnimations()
        super.onStop()
    }

    private fun buildBubbles() {
        stopBubbleAnimations()

        bubbleArea.removeAllViews()
        bubbles.clear()

        val areaWidth = bubbleArea.width

        // 大きい画面でも、泡が広がりすぎないようにする。
        val contentWidth = areaWidth.coerceAtMost(dp(400))
        val contentLeft = (areaWidth - contentWidth) / 2

        sampleWorks.forEachIndexed { index, spec ->
            val diameter = (contentWidth * spec.sizeRatio).toInt()

            val bubble = createBubble(
                rank = index + 1,
                title = getString(spec.titleRes),
                imageRes = spec.imageRes,
                diameter = diameter
            )

            // 基準位置は余白で指定する。
            // アニメーションのtranslationX・Yと分けて管理する。
            val params = FrameLayout.LayoutParams(
                diameter,
                diameter + dp(44)
            ).apply {
                gravity = Gravity.TOP or Gravity.LEFT

                leftMargin = contentLeft +
                        (contentWidth * spec.centerXRatio).toInt() -
                        diameter / 2

                topMargin = dp(spec.topDp)
            }

            bubble.alpha = 0f

            bubbleArea.addView(bubble, params)
            bubbles.add(bubble)
        }

        val requiredHeight = sampleWorks.maxOf { spec ->
            dp(spec.topDp) +
                    (contentWidth * spec.sizeRatio).toInt() +
                    dp(60)
        }

        val targetHeight = requiredHeight.coerceAtLeast(dp(500))

        if (bubbleArea.layoutParams.height != targetHeight) {
            bubbleArea.layoutParams = bubbleArea.layoutParams.apply {
                height = targetHeight
            }
        }
    }

    private fun setupWorkList() {
        val imageRes = R.drawable.ic_image_placeholder

        val works = listOf(
            PreviewWork(
                title = getString(R.string.mm_mypage_work_sample_1_text),
                genre = getString(R.string.mm_mypage_preview_genre_youth_text),
                category = getString(R.string.mm_mypage_preview_category_movie_text),
                imageRes = imageRes
            ),
            PreviewWork(
                title = getString(R.string.mm_mypage_work_sample_2_text),
                genre = getString(R.string.mm_mypage_preview_genre_youth_text),
                category = getString(R.string.mm_mypage_preview_category_anime_text),
                imageRes = imageRes
            ),
            PreviewWork(
                title = getString(R.string.mm_mypage_work_sample_3_text),
                genre = getString(R.string.mm_mypage_preview_genre_mystery_text),
                category = getString(R.string.mm_mypage_preview_category_drama_text),
                imageRes = imageRes
            ),
            PreviewWork(
                title = getString(R.string.mm_mypage_work_sample_4_text),
                genre = getString(R.string.mm_mypage_preview_genre_fantasy_text),
                category = getString(R.string.mm_mypage_preview_category_anime_text),
                imageRes = imageRes
            ),
            PreviewWork(
                title = getString(R.string.mm_mypage_work_sample_5_text),
                genre = getString(R.string.mm_mypage_preview_genre_travel_text),
                category = getString(R.string.mm_mypage_preview_category_movie_text),
                imageRes = imageRes
            ),
            PreviewWork(
                title = getString(R.string.mm_mypage_work_sample_6_text),
                genre = getString(R.string.mm_mypage_preview_genre_romance_text),
                category = getString(R.string.mm_mypage_preview_category_drama_text),
                imageRes = imageRes
            )
        )

        findViewById<RecyclerView>(R.id.rv_works).apply {
            layoutManager = GridLayoutManager(this@MyPageActivity, 3)
            isNestedScrollingEnabled = false
            adapter = PreviewWorkAdapter(works)
        }
    }

    private fun createBubble(
        rank: Int,
        title: String,
        imageRes: Int,
        diameter: Int
    ): FrameLayout {
        val container = FrameLayout(this)

        // 円形に切り抜いた作品画像。
        val image = ShapeableImageView(this).apply {
            shapeAppearanceModel = ShapeAppearanceModel.builder()
                .setAllCornerSizes(RelativeCornerSize(0.5f))
                .build()

            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(imageRes)
            setBackgroundColor(color(R.color.mm_bubble_fill))
            contentDescription = title
        }

        container.addView(
            image,
            FrameLayout.LayoutParams(diameter, diameter)
        )

        // 画像の上に薄い光沢を重ねる。
        val highlight = View(this).apply {
            setBackgroundResource(R.drawable.bg_bubble_highlight)
            importantForAccessibility =
                View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }

        container.addView(
            highlight,
            FrameLayout.LayoutParams(diameter, diameter)
        )

        // 順位のラベル。
        val rankLabel = MaterialTextView(this).apply {
            text = rank.toString()
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.mm_home_accent))

            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(color(R.color.mm_home_background))
                setStroke(dp(1), color(R.color.mm_bubble_border))
            }
        }

        container.addView(
            rankLabel,
            FrameLayout.LayoutParams(dp(32), dp(32)).apply {
                leftMargin = dp(8)
                topMargin = dp(2)
            }
        )

        // タイトルは泡と一緒に動かす。
        val titleLabel = MaterialTextView(this).apply {
            text = title
            textSize = 14f
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTextColor(color(R.color.mm_home_text))
        }

        container.addView(
            titleLabel,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(40)
            ).apply {
                topMargin = diameter + dp(4)
            }
        )

        return container
    }

    private fun startBubbleAnimations() {
        stopBubbleAnimations()

        bubbles.forEachIndexed { index, bubble ->
            bubble.alpha = 0f
            bubble.translationX = 0f

            // 各作品をランキングエリアの下から登場させる。
            val startOffset =
                (bubbleArea.height - bubble.top).toFloat()

            bubble.translationY = startOffset

            val rise = ObjectAnimator.ofFloat(
                bubble,
                View.TRANSLATION_Y,
                startOffset,
                0f
            ).apply {
                duration = 1600L
                interpolator = DecelerateInterpolator()
            }

            val fade = ObjectAnimator.ofFloat(
                bubble,
                View.ALPHA,
                0f,
                1f
            ).apply {
                duration = 700L
            }

            val entrance = AnimatorSet().apply {
                playTogether(rise, fade)
                startDelay = index * 180L

                addListener(object : AnimatorListenerAdapter() {
                    private var cancelled = false

                    override fun onAnimationCancel(animation: Animator) {
                        cancelled = true
                    }

                    override fun onAnimationEnd(animation: Animator) {
                        if (!cancelled && screenActive) {
                            startFloating(bubble, index)
                        }
                    }
                })
            }

            runningAnimations.add(entrance)
            entrance.start()
        }
    }

    private fun startFloating(bubble: View, index: Int) {
        val horizontalDistance =
            dp(if (index % 2 == 0) 3 else -3).toFloat()

        val horizontal = ObjectAnimator.ofFloat(
            bubble,
            View.TRANSLATION_X,
            0f,
            horizontalDistance
        ).apply {
            duration = 2600L + index * 180L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }

        val vertical = ObjectAnimator.ofFloat(
            bubble,
            View.TRANSLATION_Y,
            0f,
            -dp(6).toFloat()
        ).apply {
            duration = 2200L + index * 220L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }

        val floating = AnimatorSet().apply {
            playTogether(horizontal, vertical)
        }

        runningAnimations.add(floating)
        floating.start()
    }

    private fun stopBubbleAnimations() {
        runningAnimations.forEach { it.cancel() }
        runningAnimations.clear()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun color(resourceId: Int): Int {
        return ContextCompat.getColor(this, resourceId)
    }
}