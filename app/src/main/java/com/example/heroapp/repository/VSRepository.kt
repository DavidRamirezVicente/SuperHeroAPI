package com.example.heroapp.repository

import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.data.room.FavoriteHeroDatabase
import com.example.heroapp.domain.HeroServices
import com.example.heroapp.domain.model.PowerStats
import com.example.heroapp.util.suspendCatching
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class VSRepository @Inject constructor(
    private val heroService: HeroServices,
    private val db: FavoriteHeroDatabase
) {
    fun searchHeroes(name: String): Flow<List<FavoriteHero>> {
        return db.heroDao.searchByName(name)
    }

    suspend fun getHeroPowerStats(heroId: String): Result<PowerStats> {
        return suspendCatching { heroService.getHeroPowerStats(heroId) }
    }
}
