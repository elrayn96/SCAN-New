package com.intellectus.scwn

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CreateActivity : AppCompatActivity() {
    internal companion object {
        fun intent(
            host: Context, action: Creation, files: List<DemoEntry>, documentIds: IntArray
        ) =
            Intent(host, CreateActivity::class.java)
                .putExtra("action", action.name)
                .putExtra("documents", documentIds)
                .putExtra("examples", ArrayList(files) as java.io.Serializable)
    }

    private lateinit var flow: CreateFlow
    private lateinit var content: CreateContent
    private var animation: ValueAnimator? = null

    @Suppress("DEPRECATION")
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        enableEdgeToEdge()
        setContentView(R.layout.create_activity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.creation_root)) { view, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        val action = Creation.entries.firstOrNull { it.name == intent.getStringExtra("action") }
            ?: run { finish(); return }
        flow = state?.getSerializable("flow") as? CreateFlow
            ?: CreateFlow(action, getString(R.string.blank_default))
        val files = (intent.getSerializableExtra("examples") as? List<*>)
            .orEmpty().filterIsInstance<DemoEntry>()
        val documents = intent.getIntArrayExtra("documents")?.toSet().orEmpty()
        content = CreateContent(this, flow, files, documents, ::render, ::goBack)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goBack()
        })
        render()
        val y = state?.getInt("scroll") ?: 0
        if (y > 0) content.scroll.post { content.scroll.scrollTo(0, y) }
    }

    private fun goBack() {
        if (flow.back()) render() else finish()
    }

    private fun render() {
        stopProgress()
        content.render()
        if (flow.step == CreateStep.PROGRESS && lifecycle.currentState.isAtLeast(
                androidx.lifecycle.Lifecycle.State.STARTED)) startProgress()
    }

    override fun onResume() {
        super.onResume()
        if (::flow.isInitialized && flow.step == CreateStep.PROGRESS) startProgress()
    }

    private fun startProgress() {
        if (animation != null) return
        if (!ValueAnimator.areAnimatorsEnabled()) {
            flow.advance(100)
            render()
            return
        }
        val animator = ValueAnimator.ofInt(flow.progress, 100)
        animation = animator
        animator.duration = (100 - flow.progress) * 24L
        animator.addUpdateListener {
            flow.advance(it.animatedValue as Int)
            if (flow.step == CreateStep.RESULT) render() else content.updateProgress()
        }
        animator.start()
    }

    private fun stopProgress() {
        animation?.removeAllUpdateListeners()
        animation?.cancel()
        animation = null
    }

    override fun onPause() {
        stopProgress()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::flow.isInitialized) {
            outState.putSerializable("flow", flow)
            outState.putInt("scroll", content.scroll.scrollY)
        }
        super.onSaveInstanceState(outState)
    }
}
