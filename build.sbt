organization := "io.github.omar-s-ta"
name := "elven"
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

scalaVersion := "3.10.1"

scalacOptions ++= Seq(
  "-deprecation",
  "-feature",
  "-unchecked"
)

Compile / doc / scalacOptions ++= {
  val ref = if (isSnapshot.value) "main" else s"v${version.value}"
  Seq(
    "-project",
    name.value,
    "-project-version",
    version.value,
    "-social-links:github::https://github.com/omar-s-ta/elven",
    s"-source-links:${baseDirectory.value.toPath.resolve("src")}=github://omar-s-ta/elven/$ref#src"
  )
}

libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
