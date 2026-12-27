/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

/** Shown as the home screen title. Change it to your launcher's name. */
private const val HomeTitle = "MY LAUNCHER"

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        val ctx = rememberAnimatedContext(isVisible = isVisible)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .animated(ctx)
        ) {
            AccountBar(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
                onAccountClick = {
                    backStackViewModel.mainScreen.navigateTo(
                        screenKey = NestedNavKey.AccountManager(FirstLoginMenu.NONE),
                        useClassEquality = true
                    )
                },
                onVersionsClick = { backStackViewModel.toVersionsManager() }
            )

            Text(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp),
                text = HomeTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )

            InstanceCard(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .width(320.dp),
                onVersionsClick = { backStackViewModel.toVersionsManager() },
                onSettingsClick = navigateToVersions
            )

            Button(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(180.dp)
                    .height(60.dp),
                onClick = { onLaunchGame(null) }
            ) {
                Text(
                    text = stringResource(R.string.main_launch_game),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
            }
        }
    }
}

private fun ScreenBackStackViewModel.toVersionsManager() {
    mainScreen.removeAndNavigateTo(
        remove = NestedNavKey.VersionSettings::class,
        screenKey = NormalNavKey.VersionsManager
    )
}

@Composable
private fun AccountBar(
    onAccountClick: () -> Unit,
    onVersionsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val current by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val account = current

    BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.extraLarge) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onAccountClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (account != null) {
                    PlayerFace(account = account, avatarSize = 40.dp)
                } else {
                    Icon(
                        modifier = Modifier.size(40.dp),
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null
                    )
                }
                Column {
                    Text(
                        text = account?.username ?: stringResource(R.string.account_add_new_account),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                    account?.let {
                        Text(
                            text = getAccountTypeName(it),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            IconButton(onClick = onVersionsClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_folder_filled),
                    contentDescription = stringResource(R.string.versions_manage_install_new)
                )
            }
        }
    }
}

/** Selected instance on top, a row of instance icons below for quick switching. */
@Composable
private fun InstanceCard(
    onVersionsClick: () -> Unit,
    onSettingsClick: (Version) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val current by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val version = current

    BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when {
                isRefreshing -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                version == null -> Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onVersionsClick)
                        .padding(8.dp),
                    text = stringResource(R.string.versions_manage_no_versions)
                )
                else -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VersionIconImage(version = version, modifier = Modifier.size(40.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onVersionsClick)
                        ) {
                            MarqueeText(
                                text = version.getVersionName(),
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (version.isValid()) {
                                MarqueeText(
                                    text = version.getVersionSummary(),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        IconButton(onClick = { onSettingsClick(version) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_settings_filled),
                                contentDescription = stringResource(R.string.versions_manage_settings)
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(versions) { item ->
                            BackgroundCard(
                                shape = MaterialTheme.shapes.medium,
                                border = if (item == version) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else null,
                                onClick = { VersionsManager.saveVersion(item) }
                            ) {
                                VersionIconImage(
                                    version = item,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
