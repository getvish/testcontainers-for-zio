/*
 * Copyright 2021 io.github.scottweaver
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.scottweaver
package zillen

import zio.*
import zio.prelude.*

import models.*

private[zillen] trait ModelOps:
  self: FailureOps =>

  def makeContainerName(name: String): Validation[String, ContainerName] =
    ContainerName.make(name)

  def makeContainerNameZIO(name: String): DockerIO[Any, ContainerName] =
    makeContainerName(name).toZIO
      .mapError(DockerContainerFailure.InvalidDockerConfiguration(_))

  def makeExposedTCPPorts(ports: Int*): ProtocolPort.Exposed =
    ProtocolPort.Exposed.make(ports.map(makeTCPPort)*)

  def makeEnv(kvs: (String, String)*): Env = Env.make(kvs*)

  def makeHostConfig(portMap: PortMap): HostConfig =
    HostConfig(portMap)

  def makeImage(imageTag: String): Validation[String, Image] = Image.make(imageTag)

  def makeImageZIO(imageTag: String): DockerIO[Any, Image] =
    makeImage(imageTag).toZIO
      .mapError(DockerContainerFailure.InvalidDockerConfiguration(_))

  def mirrorExposedPorts(ports: ExposedPorts) =
    val portMaps = ports.ports.map(pp => pp -> NonEmptyChunk(HostInterface.fromPortProtocol(pp)))
    PortMap.make(portMaps*)

  def automapExposedPorts(exposed: ProtocolPort.Exposed): DockerIO[Network, PortMap] =
    PortMap
      .makeFromExposedPorts(exposed)

  def makeTCPPort(port: Int): ProtocolPort = ProtocolPort.makeTCPPort(port)

  def makeUDPPort(port: Int): ProtocolPort = ProtocolPort.makeUDPPort(port)

  def makeSCTPPort(port: Int): ProtocolPort = ProtocolPort.makeSCTPPort(port)

  object protocol:
    val SCTP = Protocol.SCTP
    val TCP  = Protocol.TCP
    val UDP  = Protocol.UDP

  object status:
    import models.State.*
    val Created    = Status.Created
    val Running    = Status.Running
    val Paused     = Status.Paused
    val Restarting = Status.Restarting
    val Exited     = Status.Exited
    val Dead       = Status.Dead
