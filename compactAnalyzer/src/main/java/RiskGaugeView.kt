import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class RiskGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var score = 0
    private var sweepAngle = 0f

    private val bgPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 25f
        isAntiAlias = true
    }

    private val progressPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 25f
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        textSize = 45f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val rect = RectF(40f, 40f, width - 40f, height - 40f)

        // background arc
        canvas.drawArc(rect, 180f, 180f, false, bgPaint)

        // risk color
        val color = when {
            score < 30 -> Color.GREEN
            score < 70 -> Color.YELLOW
            else -> Color.RED
        }

        progressPaint.color = color
        textPaint.color = color

        // progress arc
        canvas.drawArc(rect, 180f, sweepAngle, false, progressPaint)

        // score text
        canvas.drawText(
            "Score $score",
            width / 2f,
            height / 2f + 15f,
            textPaint
        )
    }

    fun setScore(score: Int) {
        this.score = score

        val targetAngle = (score / 100f) * 180f

        ValueAnimator.ofFloat(0f, targetAngle).apply {
            duration = 800
            addUpdateListener {
                sweepAngle = it.animatedValue as Float
                invalidate()
            }
        }.start()
    }
}