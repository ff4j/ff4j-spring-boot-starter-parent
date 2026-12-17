/*-
 * #%L
 * ff4j-spring-boot-autoconfigure-common
 * %%
 * Copyright (C) 2013 - 2026 FF4J
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */
package org.ff4j.spring.boot.autoconfigure.common

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springdoc.core.properties.SpringDocConfigProperties
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.support.DefaultListableBeanFactory
import org.springframework.mock.env.MockEnvironment

/**
 * Plain unit tests (no Spring context) for the autoconfigure-common beans and properties.
 */
class FF4JConfigurationUnitTest {

  @Test
  fun auditIsDisabledByDefault() {
    val configuration = FF4JConfiguration()

    assertThat(configuration.isAuditEnabled).isFalse
    assertThat(configuration.getFF4J().isEnableAudit).isFalse
  }

  @Test
  fun auditFlagIsAppliedToFF4j() {
    val configuration = FF4JConfiguration()
    configuration.isAuditEnabled = true

    assertThat(configuration.isAuditEnabled).isTrue
    assertThat(configuration.getFF4J().isEnableAudit).isTrue
  }

  @Test
  fun propertiesHaveDocumentedDefaults() {
    val properties = FF4JConfigurationProperties()

    assertThat(properties.api.contextPath).isEqualTo("/api/ff4j")
    assertThat(properties.api.springDoc.enabled).isFalse
    assertThat(properties.api.springDoc.group).isEqualTo("ff4j")
    assertThat(properties.audit.enabled).isFalse
    assertThat(properties.webConsole.enabled).isFalse
    assertThat(properties.webConsole.contextPath).isEqualTo("/ff4j-web-console")
  }

  @Test
  fun propertiesCanBeOverridden() {
    val properties = FF4JConfigurationProperties(
      api = FF4JConfigurationProperties.Api("/custom", FF4JConfigurationProperties.SpringDoc(true, "grp")),
      audit = FF4JConfigurationProperties.Audit(true),
      webConsole = FF4JConfigurationProperties.WebConsole(true, "/console")
    )

    assertThat(properties.api.contextPath).isEqualTo("/custom")
    assertThat(properties.api.springDoc.enabled).isTrue
    assertThat(properties.api.springDoc.group).isEqualTo("grp")
    assertThat(properties.audit.enabled).isTrue
    assertThat(properties.webConsole.enabled).isTrue
    assertThat(properties.webConsole.contextPath).isEqualTo("/console")
  }

  @Test
  fun openApiExcludesFF4jPathsWhenSpringDocDisabled() {
    val properties = FF4JConfigurationProperties(api = FF4JConfigurationProperties.Api("/custom"))
    val springDocProperties = SpringDocConfigProperties()

    FF4JOpenApiConfiguration()
      .ff4jOpenApiPathsExclusion(properties, providerOf(springDocProperties))
      .afterPropertiesSet()

    assertThat(springDocProperties.pathsToExclude).containsExactly("/custom/**")
  }

  @Test
  fun openApiExclusionIsNoOpWithoutSpringDocProperties() {
    val properties = FF4JConfigurationProperties(api = FF4JConfigurationProperties.Api("/custom"))

    FF4JOpenApiConfiguration()
      .ff4jOpenApiPathsExclusion(properties, DefaultListableBeanFactory().getBeanProvider(SpringDocConfigProperties::class.java))
      .afterPropertiesSet()
  }

  @Test
  fun groupedOpenApiMatchesFF4jContextPath() {
    val environment = MockEnvironment()
      .withProperty("ff4j.api.context-path", "/custom")
      .withProperty("ff4j.api.spring-doc.enabled", "true")
      .withProperty("ff4j.api.spring-doc.group", "grp")

    val groupedOpenApi = FF4JOpenApiConfiguration().groupApiEnabled(environment)

    assertThat(groupedOpenApi.group).isEqualTo("grp")
    assertThat(groupedOpenApi.pathsToMatch).containsExactly("/custom/**")
  }

  @Test
  fun groupedOpenApiUsesDefaultsWhenNoPropertiesSet() {
    val groupedOpenApi = FF4JOpenApiConfiguration().groupApiEnabled(MockEnvironment())

    assertThat(groupedOpenApi.group).isEqualTo("ff4j")
    assertThat(groupedOpenApi.pathsToMatch).containsExactly("/api/ff4j/**")
  }

  private fun providerOf(springDocProperties: SpringDocConfigProperties): ObjectProvider<SpringDocConfigProperties> {
    val beanFactory = DefaultListableBeanFactory()
    beanFactory.registerSingleton("springDocConfigProperties", springDocProperties)
    return beanFactory.getBeanProvider(SpringDocConfigProperties::class.java)
  }
}
