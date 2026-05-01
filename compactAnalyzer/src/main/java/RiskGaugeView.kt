import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class RiskGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var score = 0
    private var sweepAngle = 0f

    private val strokeWidth = 30f

    private val backgroundPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        this.strokeWidth = this@RiskGaugeView.strokeWidth
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint().apply {
        style = Paint.Style.STROKE
        this.strokeWidth = this@RiskGaugeView.strokeWidth
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint().apply {
        color = Color.BLACK
        textSize = 50f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val padding = 60f

        val rect = RectF(
            padding,
            padding,
            width - padding,
            height - padding
        )

        // background arc
        canvas.drawArc(rect, 180f, 180f, false, backgroundPaint)

        // simple color logic
        progressPaint.color = when {
            score < 30 -> Color.GREEN
            score < 70 -> Color.YELLOW
            else -> Color.RED
        }

        // progress arc
        canvas.drawArc(rect, 180f, sweepAngle, false, progressPaint)

        // score text
        canvas.drawText(
            "Score: $score",
            width / 2f,
            height / 2f,
            textPaint
        )
    }

    fun setScore(newScore: Int) {
        score = newScore

        val targetAngle = (score / 100f) * 180f

        ValueAnimator.ofFloat(0f, targetAngle).apply {
            duration = 1000
            addUpdateListener {
                sweepAngle = it.animatedValue as Float
                invalidate()
            }
        }.start()
    }
}