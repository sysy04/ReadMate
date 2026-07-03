import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.termproject.CompletedBooksFragment
import com.example.termproject.LikedBooksFragment

class ViewPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int {
        return 2  // 찜한 책 목록 + 완독 책 목록
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LikedBooksFragment() // 찜한 책 목록
            1 -> CompletedBooksFragment() // 완독 책 목록
            else -> throw IllegalStateException("Invalid position")
        }
    }
}

