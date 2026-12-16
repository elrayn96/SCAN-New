package com.intellectus.scwn

import android.os.Bundle
import androidx.core.view.doOnPreDraw
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CreateSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.create_sheet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (savedInstanceState == null && android.animation.ValueAnimator.areAnimatorsEnabled()) {
            view.doOnPreDraw { panel ->
                panel.pivotX = panel.width / 2f
                panel.pivotY = panel.height.toFloat()
                panel.scaleX = 0.35f
                panel.scaleY = 0.35f
                panel.alpha = 0f
                panel.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(220)
                    .setInterpolator(android.view.animation.DecelerateInterpolator()).start()
            }
        }
        val menu = view.findViewById<LinearLayout>(R.id.create_options)
        val host = requireActivity() as MainActivity
        HomeViews(requireContext()).creationActions(menu) {
            dismiss()
            host.openCreation(it)
        }
        view.findViewById<View>(R.id.close_create).setOnClickListener { dismiss() }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?) =
        (super.onCreateDialog(savedInstanceState) as BottomSheetDialog).apply {
            window?.setWindowAnimations(0)
        }

    override fun onStart() {
        super.onStart()
        val sheet = dialog as? BottomSheetDialog ?: return
        sheet.configurePanel()
        rotate(true)
    }

    private fun rotate(open: Boolean) {
        val angle = if (open) 135f else 0f
        listOf(view?.findViewById<View>(R.id.close_create), activity?.findViewById<View>(R.id.create))
            .filterNotNull().forEach {
                it.animate().cancel()
                if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    it.animate().rotation(angle).setDuration(200).start()
                } else it.rotation = angle
            }
    }

    override fun onDismiss(dialog: android.content.DialogInterface) {
        rotate(false)
        super.onDismiss(dialog)
    }
}
