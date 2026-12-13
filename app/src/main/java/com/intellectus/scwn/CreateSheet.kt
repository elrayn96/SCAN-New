package com.intellectus.scwn

import android.os.Bundle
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
        val menu = view.findViewById<LinearLayout>(R.id.create_options)
        with(CreateViews(requireContext())) {
            Creation.entries.forEach { kind ->
                menu.put(menuItem(kind) {
                    val host = requireActivity() as MainActivity
                    dismiss()
                    host.openCreation(kind)
                }, gap = 8)
            }
        }
        view.findViewById<View>(R.id.close_create).setOnClickListener { dismiss() }
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }
}
