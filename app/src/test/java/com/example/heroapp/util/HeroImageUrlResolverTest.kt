package com.example.heroapp.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroImageUrlResolverTest {

    @Test
    fun resolve_replacesSuperHeroDbUrlWithJsDelivrCdn() {
        val result = HeroImageUrlResolver.resolve(
            id = "69",
            name = "Batman",
            rawUrl = "https://www.superherodb.com/pictures2/portraits/10/100/10441.jpg"
        )
        assertEquals(
            "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/images/md/69-batman.jpg",
            result
        )
    }

    @Test
    fun resolve_handlesAkababSlugEdgeCases() {
        assertEquals("114-bling!", "114-${HeroImageUrlResolver.buildSlug("Bling!")}")
        assertEquals("353-james-t.-kirk", "353-${HeroImageUrlResolver.buildSlug("James T. Kirk")}")
        assertEquals("538-ras-al-ghul", "538-${HeroImageUrlResolver.buildSlug("Ra's Al Ghul")}")
    }

    @Test
    fun resolve_usesCdnWhenRawUrlIsBlankOrNull() {
        assertEquals(
            "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/images/sm/9-agent-13.jpg",
            HeroImageUrlResolver.resolve(id = "9", name = "Agent 13", rawUrl = null, size = HeroImageSize.SM)
        )
        assertEquals(
            "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/images/lg/70-batman.jpg",
            HeroImageUrlResolver.resolve(id = "70", name = "Batman", rawUrl = "   ", size = HeroImageSize.LG)
        )
    }

    @Test
    fun resolve_preservesNonBlockedHttpsUrlAndUpgradesHttp() {
        val httpsUrl = "https://example.com/heroes/custom.jpg"
        assertEquals(
            httpsUrl,
            HeroImageUrlResolver.resolve(id = "1", name = "Custom", rawUrl = httpsUrl)
        )
        assertEquals(
            "https://example.com/heroes/custom.jpg",
            HeroImageUrlResolver.resolve(id = "1", name = "Custom", rawUrl = "http://example.com/heroes/custom.jpg")
        )
    }

    @Test
    fun buildCdnUrl_returnsEmptyForBlankInputs() {
        assertEquals("", HeroImageUrlResolver.buildCdnUrl(id = "", name = "Batman"))
        assertEquals("", HeroImageUrlResolver.buildCdnUrl(id = "69", name = "   "))
    }

    @Test
    fun isBlockedSource_detectsSuperHeroDb() {
        assertTrue(HeroImageUrlResolver.isBlockedSource("https://www.superherodb.com/pictures2/portraits/10/100/639.jpg"))
        assertFalse(HeroImageUrlResolver.isBlockedSource("https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/images/md/69-batman.jpg"))
        assertFalse(HeroImageUrlResolver.isBlockedSource(null))
    }
}
