/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface MyPermissionsResponse {

    permissions?: Array<string>;

    rootTeamId?: string;
}

export function instanceOfMyPermissionsResponse(value: object): value is MyPermissionsResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function MyPermissionsResponseFromJSON(json: any): MyPermissionsResponse {
    return MyPermissionsResponseFromJSONTyped(json, false);
}

export function MyPermissionsResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): MyPermissionsResponse {
    if (json == null) {
        return json;
    }
    return {

        'permissions': json['permissions'] == null ? undefined : json['permissions'],
        'rootTeamId': json['rootTeamId'] == null ? undefined : json['rootTeamId'],
    };
}

export function MyPermissionsResponseToJSON(json: any): MyPermissionsResponse {
    return MyPermissionsResponseToJSONTyped(json, false);
}

export function MyPermissionsResponseToJSONTyped(value?: MyPermissionsResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'permissions': value['permissions'],
        'rootTeamId': value['rootTeamId'],
    };
}
