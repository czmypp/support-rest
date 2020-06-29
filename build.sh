root=`pwd`

version=1.0.0

function colorful() {
    ${root}/colorful.sh $1 "$2"
}

colorful --alert "START BUILDING GENIUS AUTH "
colorful --danger "SCRIPT AUTHOR: 4everlynn "
colorful --danger "SCRIPT VERSION: ${version} "

dist=${root}/dist

repo=${root}/repo

settings=${root}/settings.xml

colorful --success "MAVEN PACKAGING"

mvn -Dmaven.repo.local=${repo} -DskipTests=true --settings ${settings} package

mkdir ${dist}

cd ./target/ && cp *.jar "${dist}/${NAME}.jar"

colorful --primary "BUILD SUCCESS"