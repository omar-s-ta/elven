organization := "io.github.omar-s-ta"
name := "elven"
version := "0.1.0-SNAPSHOT"
description := "Zero-dependency Scala 3 toolkit for Advent of Code and algorithmic puzzles."

homepage := Some(url("https://github.com/omar-s-ta/elven"))
licenses := Seq(
  "Apache-2.0" -> url("https://www.apache.org/licenses/LICENSE-2.0")
)
scmInfo := Some(
  ScmInfo(
    browseUrl = url("https://github.com/omar-s-ta/elven"),
    connection = "scm:git:https://github.com/omar-s-ta/elven.git",
    devConnection = Some("scm:git:git@github.com:omar-s-ta/elven.git")
  )
)
developers := List(
  Developer(
    id = "omar-s-ta",
    name = "Omar Saber",
    email = "omar.sebres@gmail.com",
    url = url("https://github.com/omar-s-ta")
  )
)

scalaVersion := "3.10.1"

scalacOptions ++= Seq(
  "-deprecation",
  "-feature",
  "-unchecked"
)

Compile / doc / scalacOptions ++= Seq(
  "-project",
  name.value,
  "-project-version",
  version.value,
  "-social-links:github::https://github.com/omar-s-ta/elven",
  s"-source-links:${baseDirectory.value.toPath.resolve("src")}=github://omar-s-ta/elven/main#src"
)

libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
