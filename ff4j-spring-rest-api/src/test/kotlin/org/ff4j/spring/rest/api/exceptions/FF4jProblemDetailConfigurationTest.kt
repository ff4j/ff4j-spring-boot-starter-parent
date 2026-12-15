/*-
 * #%L
 * ff4j-spring-rest-api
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

package org.ff4j.spring.rest.api.exceptions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner
import org.springframework.boot.test.context.runner.WebApplicationContextRunner
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.mock.http.client.MockClientHttpRequest
import org.springframework.web.ErrorResponse
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.net.URI

/**
 * @author [Paul Williams](mailto:paul58914080@gmail.com)
 */
class FF4jProblemDetailConfigurationTest {

  private val mvc = FF4jWebMvcProblemDetailConfiguration::class.java
  private val webFlux = FF4jWebFluxProblemDetailConfiguration::class.java

  private fun instanceFor(
    path: String, apiContextPath: String = "/api/ff4j", existing: URI? = null
  ): URI? {
    val detail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply { instance = existing }
    FF4jProblemDetailInterceptor(apiContextPath)
      .handleError(detail, null, MockClientHttpRequest(HttpMethod.GET, URI.create("http://localhost$path")))
    return detail.instance
  }

  @Test
  fun instanceIsTheRequestPathForFF4jEndpoints() {
    assertThat(instanceFor("/api/ff4j")).isEqualTo(URI.create("/api/ff4j"))
    assertThat(instanceFor("/app/api/ff4j/check/a%20b?x=1")).isEqualTo(URI.create("/app/api/ff4j/check/a%20b"))
    assertThat(instanceFor("/custom/check/cart", "/custom")).isEqualTo(URI.create("/custom/check/cart"))
  }

  @Test
  fun otherEndpointsAndExistingInstancesAreLeftUntouched() {
    assertThat(instanceFor("/orders/1")).isNull()
    assertThat(instanceFor("/api/ff4j-other")).isNull()
    assertThat(instanceFor("/api/ff4j/check/cart", existing = URI.create("urn:id:1"))).isEqualTo(URI.create("urn:id:1"))
  }

  @Test
  fun onlyTheMvcConfigurationAppliesToServletApplications() {
    WebApplicationContextRunner().withUserConfiguration(mvc, webFlux).run {
      assertThat(it).hasSingleBean(mvc).doesNotHaveBean(webFlux)
    }
  }

  @Test
  fun onlyTheWebFluxConfigurationAppliesToReactiveApplications() {
    ReactiveWebApplicationContextRunner()
      .withClassLoader(FilteredClassLoader(WebMvcConfigurer::class.java))
      .withInitializer { context ->
        // component scan, as done by the auto configuration, so that the mvc class is never loaded
        (context as org.springframework.context.annotation.AnnotationConfigRegistry)
          .scan("org.ff4j.spring.rest.api.exceptions")
      }
      .run {
        assertThat(it).hasNotFailed().hasSingleBean(webFlux)
        assertThat(it.containsBean("FF4jWebMvcProblemDetailConfiguration")).isFalse()
        val interceptors = mutableListOf<ErrorResponse.Interceptor>()
        it.getBean(webFlux).addErrorResponseInterceptors(interceptors)
        assertThat(interceptors).hasSize(1)
      }
  }
}
