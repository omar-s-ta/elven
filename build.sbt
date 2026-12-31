import scala.scalanative.build.*
import scala.scalanative.sbtplugin.ScalaNativePlugin.autoImport.*

lazy val scala3 = "3.10.1"

organization := "io.github.omar-s-ta"
versionScheme := Some("early-semver")
description := "Zero-dependency Scala 3 toolkit for Advent of Code and algorithmic puzzles."

homepage := Some(uri("https://github.com/omar-s-ta/elven"))
licenses := Seq(
  "Apache-2.0" -> uri("https://www.apache.org/licenses/LICENSE-2.0")
)
scmInfo := Some(
  ScmInfo(
    browseUrl = uri("https://github.com/omar-s-ta/elven"),
    connection = "scm:git:https://github.com/omar-s-ta/elven.git",
    devConnection = Some("scm:git:git@github.com:omar-s-ta/elven.git")
  )
)
developers := List(
  Developer(
    id = "omar-s-ta",
    name = "Omar Saber",
    email = "omar.sebres@gmail.com",
    url = uri("https://github.com/omar-s-ta")
  )
)

scalaVersion := scala3

scalacOptions ++= Seq(
  "-deprecation",
  "-feature",
  "-unchecked"
)

lazy val root = (project in file("."))
  .aggregate(elven.projectRefs*)
  .settings(
    name := "elven-root",
    publish / skip := true,
    Compile / sources := Nil,
    Test / sources := Nil,
    Compile / resources := Nil,
    Test / resources := Nil
  )

lazy val elven = (projectMatrix in file("."))
  .settings(
    name := "elven",
    libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test,
    Compile / doc / scalacOptions ++= {
      val ref = if isSnapshot.value then "main" else s"v${version.value}"
      val srcRoot = (LocalRootProject / baseDirectory).value.toPath.resolve("src")
      Seq(
        "-project",
        name.value,
        "-project-version",
        version.value,
        "-social-links:github::https://github.com/omar-s-ta/elven",
        s"-source-links:$srcRoot=github://omar-s-ta/elven/$ref#src"
      )
    }
  )
  .jvmPlatform(scalaVersions = Seq(scala3))
  .nativePlatform(
    scalaVersions = Seq(scala3),
    settings = Seq(
      Compile / doc / scalacOptions ~= (_.filterNot(_.startsWith("-Xplugin"))),
      Test / nativeConfig ~= (_.withEmbedResources(true))
    )
  )
