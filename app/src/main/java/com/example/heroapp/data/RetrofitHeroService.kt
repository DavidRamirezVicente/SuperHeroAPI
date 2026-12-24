package com.example.heroapp.data

import com.example.heroapp.data.remote.HeroApi
import com.example.heroapp.domain.HeroServices
import com.example.heroapp.domain.mapper.HeroMapper
import com.example.heroapp.domain.model.Hero
import com.example.heroapp.domain.model.PowerStats
import com.example.heroapp.util.Constants
import java.util.concurrent.ConcurrentHashMap

class RetrofitHeroService(private val api: HeroApi) : HeroServices {

    private val heroesById = ConcurrentHashMap<String, Hero>()
    private val powerStatsById = ConcurrentHashMap<String, PowerStats>()

    override suspend fun searchHeroByName(name: String): List<Hero> {
        val query = name.trim()
        if (query.isEmpty()) return emptyList()

        val heroResponse = api.getHeroList(Constants.apiKey, query)
        if (heroResponse.response.equals("error", ignoreCase = true) && heroResponse.heroList.isNullOrEmpty()) {
            return emptyList()
        }

        return heroResponse.heroList.orEmpty().map { item ->
            HeroMapper.buildFrom(item).also(::cacheHero)
        }
    }

    override suspend fun getHeroDetails(heroId: String): Hero {
        heroesById[heroId]?.let { return it }

        val heroResponse = api.getHeroDetails(Constants.apiKey, heroId)
        if (heroResponse.response.equals("error", ignoreCase = true) || heroResponse.id.isBlank()) {
            throw IllegalStateException(heroResponse.error ?: "Hero not found")
        }

        return HeroMapper.buildFrom(heroResponse).also(::cacheHero)
    }

    override suspend fun getHeroPowerStats(heroId: String): PowerStats {
        powerStatsById[heroId]?.let { return it }

        val powerStatResponse = api.getPowerStats(Constants.apiKey, heroId)
        if (powerStatResponse.response.equals("error", ignoreCase = true)) {
            throw IllegalStateException(powerStatResponse.error ?: "Powerstats not found")
        }

        return HeroMapper.mapPowerStats(powerStatResponse).also { stats ->
            powerStatsById[heroId] = stats
        }
    }

    private fun cacheHero(hero: Hero) {
        if (hero.id.isNotBlank()) {
            heroesById[hero.id] = hero
            powerStatsById[hero.id] = hero.powerstats
        }
    }
}
