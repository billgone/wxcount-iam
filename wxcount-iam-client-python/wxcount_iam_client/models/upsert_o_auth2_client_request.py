  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class UpsertOAuth2ClientRequest(BaseModel):
     # noqa: E501
    access_token_ttl_seconds: Optional[StrictInt] = Field(default=None, alias="accessTokenTtlSeconds")
    client_id: Annotated[str, Field(min_length=0, strict=True, max_length=128)] = Field(alias="clientId")
    client_secret: Annotated[str, Field(min_length=0, strict=True, max_length=128)] = Field(alias="clientSecret")
    grant_types: Optional[Annotated[List[StrictStr], Field(min_length=1, max_length=2147483647)]] = Field(default=None, alias="grantTypes")
    scopes: Optional[Annotated[List[StrictStr], Field(min_length=1, max_length=2147483647)]] = None
    tenant_code: Annotated[str, Field(min_length=0, strict=True, max_length=64)] = Field(alias="tenantCode")
    __properties: ClassVar[List[str]] = ["accessTokenTtlSeconds", "clientId", "clientSecret", "grantTypes", "scopes", "tenantCode"]

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "accessTokenTtlSeconds": obj.get("accessTokenTtlSeconds"),
            "clientId": obj.get("clientId"),
            "clientSecret": obj.get("clientSecret"),
            "grantTypes": obj.get("grantTypes"),
            "scopes": obj.get("scopes"),
            "tenantCode": obj.get("tenantCode")
        })
        return _obj
