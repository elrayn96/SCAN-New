package com.intellectus.scwn

import org.junit.rules.ExternalResource

internal class ExampleFixture : ExternalResource() {
    private val files=MainActivity.filesFactory
    private val panels=MainActivity.panelsFactory
    override fun before() {
        MainActivity.filesFactory={ DemoFiles(true) }
        MainActivity.panelsFactory={ InterfaceState(true) }
    }
    override fun after() {
        MainActivity.filesFactory=files
        MainActivity.panelsFactory=panels
    }
}
