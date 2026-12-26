package com.intellectus.scwn

import android.app.Dialog
import android.view.*
import android.widget.*
import androidx.core.view.ViewCompat
import java.util.concurrent.ExecutorService
import kotlin.math.*

internal class SessionGrid(private val host:ScanActivity,private val session:CaptureSession,
    private val cache:ReviewCache,private val executor:ExecutorService,private val active:Shot):HomeViews(host) {
    private val dialog=Dialog(host,android.R.style.Theme_Material_NoActionBar)
    private val scroll=ScrollView(host)
    private val board=FrameLayout(host)
    private val order=session.pages.toMutableList()
    private val tiles=mutableMapOf<Shot,LinearLayout>()
    private val past=mutableListOf<List<Shot>>()
    private val future=mutableListOf<List<Shot>>()
    private var start=order.toList()
    private var drag:Shot?=null
    private var pitch=1
    private var columns=2
    private var pointerY=0f
    private var pointerX=0f
    private var anchorX=0f
    private var anchorY=0f
    private val undo=tool(R.drawable.edit_undo,str(R.string.crop_undo)) { step(past,future) }
    private val redo=tool(R.drawable.edit_redo,str(R.string.crop_redo)) { step(future,past) }
    private val auto=object:Runnable {
        override fun run() {
            if(drag==null || !dialog.isShowing) return
            val delta=when {
                pointerY<dp(50) -> -dp(9)
                pointerY>scroll.height-dp(50) -> dp(9)
                else -> 0
            }
            if(delta!=0) { scroll.scrollBy(0,delta); track() }
            scroll.postOnAnimation(this)
        }
    }

    private fun step(from:MutableList<List<Shot>>,to:MutableList<List<Shot>>) {
        if(drag!=null || from.isEmpty()) return
        to.add(order.toList())
        order.clear()
        order.addAll(from.removeAt(from.lastIndex))
        place()
    }
    private fun move(p:Shot,index:Int) {
        if(index !in order.indices || order[index]==p) return
        order.remove(p)
        order.add(index,p)
        place()
    }
    private fun place(animated:Boolean=true) {
        undo.isEnabled=past.isNotEmpty()
        redo.isEnabled=future.isNotEmpty()
        for((i,p) in order.withIndex()) {
            val tile=tiles.getValue(p)
            (tile.getChildAt(1) as TextView).text=(i+1).toString()
            tile.contentDescription=str(R.string.crop_page,i+1)
            if(p==drag) continue
            val x=(i%columns)*pitch.toFloat()
            val y=(i/columns)*pitch.toFloat()
            tile.animate().cancel()
            if(animated && android.animation.ValueAnimator.areAnimatorsEnabled())
                tile.animate().x(x).y(y).scaleX(1f).scaleY(1f).setDuration(155).start()
            else { tile.x=x; tile.y=y; tile.scaleX=1f; tile.scaleY=1f }
        }
        visible()
    }
    private fun visible() {
        if(pitch<=1 || executor.isShutdown) return
        order.forEachIndexed { i,p ->
            val y=i/columns*pitch-scroll.scrollY
            val image=tiles.getValue(p).getChildAt(0) as ImageView
            if(p!=drag && (y< -2*pitch || y>scroll.height+pitch)) {
                image.tag=null
                image.setImageDrawable(null)
            } else if(image.tag==null) {
                val key=Any()
                image.tag=key
                val edit=session.history(p).edit
                executor.execute {
                    val result=runCatching { cache.rendered(p,edit,384) { requireNotNull(cache.read(p,384)) } }.getOrNull()
                    host.runOnUiThread {
                        if(image.tag===key && dialog.isShowing) {
                            if(result!=null) image.setImageBitmap(result) else image.setImageResource(R.drawable.home_doc)
                        }
                    }
                }
            }
        }
    }
    private fun track() {
        val p=drag ?: return
        val tile=tiles.getValue(p)
        tile.x=pointerX-anchorX
        tile.y=pointerY+scroll.scrollY-anchorY
        val col=floor(pointerX/pitch).toInt().coerceIn(0,columns-1)
        val row=floor((pointerY+scroll.scrollY)/pitch).toInt().coerceAtLeast(0)
        val dest=min(order.lastIndex,row*columns+col)
        if(abs(pointerX-(col+.5f)*pitch)<pitch*.44f && abs(pointerY+scroll.scrollY-(row+.5f)*pitch)<pitch*.44f) move(p,dest)
    }
    private fun bind(p:Shot) {
        val tile=column()
        tiles[p]=tile
        tile.isFocusable=true
        tile.setPadding(dp(6),dp(6),dp(6),dp(6))
        tile.addView(ImageView(host).apply {
            scaleType=ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(0xff202936.toInt())
        },LinearLayout.LayoutParams(-1,0,1f))
        tile.put(label("",14,true,android.R.color.white).apply { gravity=Gravity.CENTER })
        board.addView(tile)
        for(delta in listOf(-1,1)) {
            val title=if(delta<0) R.string.pdf_move_before else R.string.pdf_move_after
            ViewCompat.addAccessibilityAction(tile,str(title)) { _,_ ->
                val next=order.indexOf(p)+delta
                if(next !in order.indices) false else {
                    past.add(order.toList()); future.clear(); move(p,next); true
                }
            }
        }
        tile.setOnLongClickListener {
            if(drag!=null) return@setOnLongClickListener false
            start=order.toList()
            drag=p
            tile.animate().cancel()
            tile.translationZ=dp(10).toFloat()
            tile.animate().scaleX(1.05f).scaleY(1.05f).setDuration(95).start()
            scroll.requestDisallowInterceptTouchEvent(true)
            scroll.postOnAnimation(auto)
            true
        }
        tile.setOnTouchListener { v,e ->
            val pos=IntArray(2)
            scroll.getLocationOnScreen(pos)
            pointerX=e.rawX-pos[0]
            pointerY=e.rawY-pos[1]
            if(e.actionMasked==MotionEvent.ACTION_DOWN) { anchorX=e.x; anchorY=e.y }
            if(drag!=p) false else {
                when(e.actionMasked) {
                    MotionEvent.ACTION_MOVE -> track()
                    MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL -> {
                        if(e.actionMasked==MotionEvent.ACTION_CANCEL) { order.clear(); order.addAll(start) }
                        else if(start!=order) { past.add(start); future.clear() }
                        drag=null
                        v.isPressed=false
                        v.translationZ=0f
                        scroll.removeCallbacks(auto)
                        scroll.requestDisallowInterceptTouchEvent(false)
                        place()
                    }
                }
                true
            }
        }
    }
    fun show() {
        val root=column()
        root.put(row().apply {
            put(tool(R.drawable.home_back,str(R.string.cam_keep)) { dialog.dismiss() })
            put(label(str(R.string.scan_reorder),15,true,android.R.color.white),1f)
            put(undo); put(redo)
            put(tool(R.drawable.create_check,str(R.string.tone_apply)) {
                if(drag==null && session.reorder(order)) {
                    dialog.dismiss()
                    host.review(order.indexOf(active))
                } else Toast.makeText(host,R.string.work_error,Toast.LENGTH_SHORT).show()
            })
            for(i in 0 until childCount) (getChildAt(i) as? ImageView)?.setColorFilter(android.graphics.Color.WHITE)
        })
        order.forEach { bind(it) }
        scroll.addView(board)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        scroll.setOnScrollChangeListener { _,_,_,_,_-> visible() }
        scroll.addOnLayoutChangeListener { _,l,_,r,_,_,_,_,_->
            if(r>l) {
                columns=max(2,(r-l)/dp(170))
                pitch=(r-l)/columns
                board.minimumHeight=((order.size+columns-1)/columns)*pitch
                tiles.values.forEach { if(it.layoutParams.width!=pitch) it.layoutParams=FrameLayout.LayoutParams(pitch,pitch) }
                place(false)
            }
        }
        dialog.setContentView(root)
        dialog.setOnDismissListener { scroll.removeCallbacks(auto) }
        dialog.show()
    }
}
