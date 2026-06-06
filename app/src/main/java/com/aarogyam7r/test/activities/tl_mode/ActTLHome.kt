package com.aarogyam7r.test.activities.tl_mode

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.Fragment
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.BaseActivity
import com.aarogyam7r.test.databinding.ActivityTlHomeBinding
import com.aarogyam7r.test.fragments.BaseFragment
import com.aarogyam7r.test.fragments.tl_mode.FragmentTLCards
import com.aarogyam7r.test.fragments.tl_mode.FragmentPendingCards
import com.aarogyam7r.test.utils.enums.CardsDataType

class ActTLHome : BaseFragment() {

    private lateinit var binding: ActivityTlHomeBinding

    private lateinit var fragmentAllCards: FragmentTLCards
    private lateinit var fragmentPendingCards: FragmentPendingCards
    private lateinit var fragmentReceivedCards: FragmentTLCards
    private lateinit var fragmentDeliveredCards: FragmentTLCards
    private lateinit var fragmentDiscardedCards: FragmentTLCards

    private lateinit var currentVisibleFragment: Fragment

    private var fragmentHandler = Handler(Looper.getMainLooper())
    private var handlerRunnable: Runnable? = null

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("current_visible_fragment_id", binding.bottomBar.selectedItemId)
        super.onSaveInstanceState(outState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = ActivityTlHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initFragments(savedInstanceState)
        setListeners()
    }

//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        binding = ActivityTlHomeBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//        applyPaddingForSystemViews()
//
//        initFragments(savedInstanceState)
//        setListeners()
//    }

    private fun setListeners() {
//        binding.toolbar.setNavigationOnClickListener {
//            finish()
//        }

        binding.bottomBar.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.all_btn -> showFragment(fragmentAllCards)
                R.id.pending_btn -> showFragment(fragmentPendingCards)
                R.id.received_btn -> showFragment(fragmentReceivedCards)
                R.id.delivered_btn -> showFragment(fragmentDeliveredCards)
                R.id.discard_btn -> showFragment(fragmentDiscardedCards)
            }
            true
        }
    }

    private fun initFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            fragmentAllCards = FragmentTLCards.newInstance(CardsDataType.ALL)
            fragmentPendingCards = FragmentPendingCards.newInstance()
            fragmentReceivedCards = FragmentTLCards.newInstance(CardsDataType.RECEIVED)
            fragmentDeliveredCards = FragmentTLCards.newInstance(CardsDataType.DELIVERED)
            fragmentDiscardedCards = FragmentTLCards.newInstance(CardsDataType.DISCARDED)

            currentVisibleFragment = fragmentAllCards

            childFragmentManager.beginTransaction()
                .add(R.id.fragContainer, fragmentAllCards, FRAGMENT_ALL_TAG)
                .commit()

            childFragmentManager.beginTransaction()
                .add(R.id.fragContainer, fragmentPendingCards, FRAGMENT_PENDING_TAG)
                .hide(fragmentPendingCards)
                .commit()

            childFragmentManager.beginTransaction()
                .add(R.id.fragContainer, fragmentReceivedCards, FRAGMENT_RECEIVED_TAG)
                .hide(fragmentReceivedCards)
                .commit()

            childFragmentManager.beginTransaction()
                .add(R.id.fragContainer, fragmentDeliveredCards, FRAGMENT_DELIVERED_TAG)
                .hide(fragmentDeliveredCards)
                .commit()

            childFragmentManager.beginTransaction()
                .add(R.id.fragContainer, fragmentDiscardedCards, FRAGMENT_DISCARDED_TAG)
                .hide(fragmentDiscardedCards)
                .commit()
        } else {
            fragmentAllCards =
                childFragmentManager.findFragmentByTag(FRAGMENT_ALL_TAG) as FragmentTLCards
            fragmentPendingCards =
                childFragmentManager.findFragmentByTag(FRAGMENT_PENDING_TAG) as FragmentPendingCards
            fragmentReceivedCards =
                childFragmentManager.findFragmentByTag(FRAGMENT_RECEIVED_TAG) as FragmentTLCards
            fragmentDeliveredCards =
                childFragmentManager.findFragmentByTag(FRAGMENT_DELIVERED_TAG) as FragmentTLCards
            fragmentDiscardedCards =
                childFragmentManager.findFragmentByTag(FRAGMENT_DISCARDED_TAG) as FragmentTLCards

            val selectedItemId = savedInstanceState.getInt("current_visible_fragment_id")

            when (selectedItemId) {
                R.id.all_btn -> currentVisibleFragment = fragmentAllCards
                R.id.pending_btn -> currentVisibleFragment = fragmentPendingCards
                R.id.received_btn -> currentVisibleFragment = fragmentReceivedCards
                R.id.delivered_btn -> currentVisibleFragment = fragmentDeliveredCards
                R.id.discard_btn -> currentVisibleFragment = fragmentDiscardedCards
            }
        }
    }

    private fun showFragment(fragment: Fragment) {
        handlerRunnable?.let {
            fragmentHandler.removeCallbacks(it)
        }

        childFragmentManager.beginTransaction()
            .hide(currentVisibleFragment)
            .commit()

        handlerRunnable = kotlinx.coroutines.Runnable {
            childFragmentManager.beginTransaction()
                .show(fragment)
                .commit()
        }
        fragmentHandler.postDelayed(handlerRunnable!!, 100)

        currentVisibleFragment = fragment
    }

    companion object {
        private const val FRAGMENT_ALL_TAG = "FragmentAllTag"
        private const val FRAGMENT_PENDING_TAG = "FragmentPendingTag"
        private const val FRAGMENT_RECEIVED_TAG = "FragmentReceivedTag"
        private const val FRAGMENT_DELIVERED_TAG = "FragmentDeliveredTag"
        private const val FRAGMENT_DISCARDED_TAG = "FragmentDiscardedTag"
    }
}