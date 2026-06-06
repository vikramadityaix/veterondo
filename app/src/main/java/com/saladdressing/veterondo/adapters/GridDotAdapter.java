package com.saladdressing.veterondo.adapters;

import android.animation.Animator;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.saladdressing.veterondo.R;
import com.saladdressing.veterondo.pojos.Dot;
import com.saladdressing.veterondo.utils.Constants;
import com.saladdressing.veterondo.utils.DrawableTinter;
import com.saladdressing.veterondo.utils.SPS;

import java.util.ArrayList;
import java.util.Random;


public class GridDotAdapter extends BaseAdapter {

    private final Handler handler = new Handler(Looper.getMainLooper());

    ArrayList<Dot> mDots;
    Context mContext;
    DrawableTinter tinter = new DrawableTinter();
    Random rand = new Random();
    SPS sps;

    LayoutInflater inflater;

    public GridDotAdapter(Context context, ArrayList<Dot> dots) {
        mContext = context;
        mDots = dots;
        inflater = LayoutInflater.from(mContext);
        sps = new SPS(mContext);
    }


    @Override
    public int getCount() {
        return mDots.size();
    }

    @Override
    public Object getItem(int position) {
        return mDots.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class ViewHolder {
        ImageView dot;
        Runnable currentRunnable;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.dot_cell, parent, false);
            holder = new ViewHolder();
            holder.dot = (ImageView) convertView.findViewById(R.id.dot_element);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
            if (holder.currentRunnable != null) {
                handler.removeCallbacks(holder.currentRunnable);
            }
            holder.dot.animate().cancel();
        }

        holder.dot.setImageDrawable(tinter.setDrawableColor(mContext, holder.dot, mDots.get(position).getColor()));

        if (sps.getPrefs().getBoolean(Constants.IS_RAINY, false)) {
            rainAnimator(holder);
        } else if (sps.getPrefs().getBoolean(Constants.IS_WINDY, false)) {
            windAnimator(holder);
        } else {
            long randTime = rand.nextInt(5000);
            if (randTime > 2000) {
                dotPulseAnimator(holder, 300, 200, randTime);
            } else {
                dotPulseAnimator2(holder, 100, 200, randTime);
            }
        }

        return convertView;
    }

    public void removeHandlerCallbacks() {
        handler.removeCallbacksAndMessages(null);
    }

    public void rainAnimator(final ViewHolder holder) {
        holder.currentRunnable = new MyRunnableThree(holder.dot, handler);
        handler.post(holder.currentRunnable);
    }

    public void windAnimator(final ViewHolder holder) {
        holder.currentRunnable = new MyRunnableFour(holder.dot, handler);
        handler.post(holder.currentRunnable);
    }

    public void dotPulseAnimator(final ViewHolder holder, final long expansion, final long contraction, final long pause) {
        holder.currentRunnable = new MyRunnableOne(holder.dot, expansion, contraction, pause, handler);
        handler.post(holder.currentRunnable);
    }

    public void dotPulseAnimator2(final ViewHolder holder, final long expansion, final long contraction, final long pause) {
        holder.currentRunnable = new MyRunnableTwo(holder.dot, expansion, contraction, pause, handler);
        handler.post(holder.currentRunnable);
    }

    private static final class MyRunnableOne implements Runnable {
        final ImageView iv;
        final long expansion;
        final long contraction;
        final long pause;
        final Handler handler;

        public MyRunnableOne(ImageView iv, long expansion, long contraction, long pause, Handler handler) {
            this.iv = iv;
            this.expansion = expansion;
            this.contraction = contraction;
            this.pause = pause;
            this.handler = handler;
        }

        public void run() {
            iv.animate().scaleX(0.5f).scaleY(0.5f).setDuration(contraction).setListener(new Animator.AnimatorListener() {
                @Override public void onAnimationStart(Animator animation) {}
                @Override public void onAnimationEnd(Animator animation) {
                    iv.animate().setDuration(expansion).scaleX(1.0f).scaleY(1.0f).setListener(null).start();
                }
                @Override public void onAnimationCancel(Animator animation) {}
                @Override public void onAnimationRepeat(Animator animation) {}
            }).start();
            handler.postDelayed(this, pause + contraction + expansion);
        }
    }

    private static final class MyRunnableTwo implements Runnable {
        final ImageView iv;
        final long expansion;
        final long contraction;
        final long pause;
        final Handler handler;

        public MyRunnableTwo(ImageView iv, long expansion, long contraction, long pause, Handler handler) {
            this.iv = iv;
            this.expansion = expansion;
            this.contraction = contraction;
            this.pause = pause;
            this.handler = handler;
        }

        public void run() {
            iv.animate().scaleX(1.2f).scaleY(1.2f).setDuration(contraction).setListener(new Animator.AnimatorListener() {
                @Override public void onAnimationStart(Animator animation) {}
                @Override public void onAnimationEnd(Animator animation) {
                    iv.animate().setDuration(expansion).scaleX(1.0f).scaleY(1.0f).setListener(null).start();
                }
                @Override public void onAnimationCancel(Animator animation) {}
                @Override public void onAnimationRepeat(Animator animation) {}
            }).start();
            handler.postDelayed(this, 700 + contraction + expansion);
        }
    }

    private static final class MyRunnableThree implements Runnable {
        final ImageView iv;
        final Handler handler;

        public MyRunnableThree(ImageView iv, Handler handler) {
            this.iv = iv;
            this.handler = handler;
        }

        public void run() {
            Random random = new Random();
            iv.animate().setDuration(400).alpha(0.0f).setStartDelay(random.nextInt(4000)).scaleY(1.7f).translationY(100).setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
                @Override public void onAnimationStart(Animator animation) {}
                @Override public void onAnimationEnd(Animator animation) {
                    iv.animate().setDuration(0).translationY(0).alpha(1.0f).scaleY(1.0f).setListener(null).start();
                }
                @Override public void onAnimationCancel(Animator animation) {}
                @Override public void onAnimationRepeat(Animator animation) {}
            }).start();
            handler.postDelayed(this, 5000);
        }
    }

    private static final class MyRunnableFour implements Runnable {
        final ImageView iv;
        final Handler handler;

        public MyRunnableFour(ImageView iv, Handler handler) {
            this.iv = iv;
            this.handler = handler;
        }

        public void run() {
            Random random = new Random();
            iv.animate().setDuration(900).alpha(0.0f).setStartDelay(random.nextInt(800)).scaleY(1.0f).translationX(100).setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
                @Override public void onAnimationStart(Animator animation) {}
                @Override public void onAnimationEnd(Animator animation) {
                    iv.animate().setDuration(0).alpha(1.0f).translationX(0).scaleY(1.0f).setListener(null).start();
                }
                @Override public void onAnimationCancel(Animator animation) {}
                @Override public void onAnimationRepeat(Animator animation) {}
            }).start();
            handler.postDelayed(this, 3000);
        }
    }
}
