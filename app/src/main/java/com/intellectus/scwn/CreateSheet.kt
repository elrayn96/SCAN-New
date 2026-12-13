package com.intellectus.scwn

import android.os.Bundle
import androidx.core.view.doOnPreDraw
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior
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
        if (activity is MainActivity) view.findViewById<View>(R.id.create_hint).visibility = View.GONE
        val menu = view.findViewById<LinearLayout>(R.id.create_options)
        with(CreateViews(requireContext())) {
            Creation.entries.forEach { kind ->
                menu.put(menuItem(kind) {
                    val host = requireActivity()
                    dismiss()
                    if (host is DemoActivity) host.openCreation(kind)
                    else (host as MainActivity).startEditor(kind.name)
                }, gap = 8)
            }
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
        sheet.window?.setDimAmount(0.32f)
        (view?.parent as? View)
            ?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        sheet.behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }
}
