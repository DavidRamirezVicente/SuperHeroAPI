package com.example.heroapp.repository

import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.data.room.FavoriteHeroDatabase
import com.example.heroapp.domain.HeroServices
import com.example.heroapp.domain.model.Hero
import com.example.heroapp.util.suspendCatching
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HeroRepository @Inject constructor(
    private val heroService: HeroServices,
    private val dataBase: FavoriteHeroDatabase
) {
    suspend fun getHeroesList(heroName: String): Result<List<Hero>> {
        return suspendCatching { heroService.searchHeroByName(heroName) }
    }

    suspend fun getHeroeInfo(heroId: String): Result<Hero> {
        return suspendCatching { heroService.getHeroDetails(heroId) }
    }

    val allFavorites: Flow<List<FavoriteHero>> = dataBase.heroDao.getFavoriteHeroes()

    suspend fun delete(heroId: String) {
        dataBase.heroDao.deleteHeroById(heroId)
    }

    suspend fun save(hero: FavoriteHero) {
        dataBase.heroDao.saveHero(hero)
    }
}
